package com.fundquest.digitalbanking.account.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.CLOSURE_PENDING_CACHE_PREFIX;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.kafka.AccountClosureTopics.ACCOUNT_CLOSURE_REQUESTED;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fundquest.digitalbanking.account.dto.AccountClosureRequest;
import com.fundquest.digitalbanking.account.dto.AccountClosureResponse;
import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.investment.service.InvestmentService;
import com.fundquest.digitalbanking.kafka.dto.AccountClosureRequestedEvent;
import com.fundquest.digitalbanking.kafka.outbox.OutboxService;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.enumeration.AccountStatus;
import com.fundquest.digitalbanking.models.enumeration.AccountType;
import com.fundquest.digitalbanking.onboarding.service.PinValidationService;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccount;
import com.fundquest.digitalbanking.usermanagement.dto.response.UserProfileResponse;
import com.fundquest.digitalbanking.util.RedisCacheUtil;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountClosureService {

  private static final String DECLINED_KEY_PREFIX = "account:closure:declined:";
  private static final long PENDING_TTL_SECONDS = 7L * 24 * 60 * 60;
  private static final long DECLINED_TTL_SECONDS = 30L * 24 * 60 * 60;
  private static final String DEFAULT_DECLINE_NOTE = "Closure request was declined";

  private final UserRepository userRepository;
  private final PinValidationService pinValidationService;
  private final UserAccountResolver userAccountResolver;
  private final RedisCacheUtil cacheUtil;
  private final OutboxService outboxService;
  private final InvestmentService investmentService;

  public AccountClosureResponse requestClosure(
      AccountType accountType, AccountClosureRequest request) {
    String userId = getCurrentUserId();

    ProfileAccount account =
        userAccountResolver
            .findAccount(userId, accountType, a -> a.status() == AccountStatus.ACTIVE)
            .filter(a -> a.status() == AccountStatus.ACTIVE && a.accountNumber() != null)
            .orElseThrow(() -> notFound(accountType));

    String pendingKey = CLOSURE_PENDING_CACHE_PREFIX + account.accountNumber();
    if (cacheUtil.hasKey(pendingKey)) {
      throw closurePending(accountType);
    }

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new BadRequestException(MSG_ACCOUNT_NOT_FOUND, ACCOUNT_NOT_FOUND));

    if (accountType == AccountType.GOAL_VEST) {
      requireNoActiveInvestments(user);
    }

    pinValidationService.verifyAndConsume(request.getPinAuthToken(), userId);

    String requestedAt = OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    outboxService.publish(
        ACCOUNT_CLOSURE_REQUESTED,
        AccountClosureRequestedEvent.builder()
            .userId(userId)
            .cbaCustomerCode(user.getCbaCustomerCode())
            .accountId(account.accountId())
            .accountNumber(account.accountNumber())
            .accountName(account.accountName())
            .accountType(accountType.name())
            .requestedAt(requestedAt)
            .build());

    // Blocks repeat requests until the closure is confirmed (or the marker expires).
    cacheUtil.cacheString(pendingKey, requestedAt, PENDING_TTL_SECONDS);
    cacheUtil.deleteKey(DECLINED_KEY_PREFIX + account.accountNumber());

    log.info(
        "GoalVest closure requested: userId={} accountNumber={}", userId, account.accountNumber());

    return AccountClosureResponse.builder()
        .accountNumber(account.accountNumber())
        .accountName(account.accountName())
        .accountType(accountType.name())
        .requestedAt(requestedAt)
        .build();
  }

  public void completeClosure(String accountNumber, boolean approved, String note) {
    if (accountNumber == null || accountNumber.isBlank()) {
      log.warn("Ignoring closure completion with no accountNumber");
      return;
    }

    cacheUtil.deleteKey(CLOSURE_PENDING_CACHE_PREFIX + accountNumber);

    if (!approved) {
      cacheUtil.cacheString(
          DECLINED_KEY_PREFIX + accountNumber,
          note != null && !note.isBlank() ? note : DEFAULT_DECLINE_NOTE,
          DECLINED_TTL_SECONDS);
      log.info("Account closure declined: accountNumber={}", accountNumber);
      return;
    }

    cacheUtil.deleteKey(DECLINED_KEY_PREFIX + accountNumber);
    log.info("Account closure approved: accountNumber={}", accountNumber);
  }

  public UserProfileResponse.AccountClosureInfo getClosureInfo(ProfileAccount account) {
    if (account == null || account.accountNumber() == null) {
      return UserProfileResponse.AccountClosureInfo.builder().pending(false).build();
    }

    String accountNumber = account.accountNumber();
    if (cacheUtil.hasKey(CLOSURE_PENDING_CACHE_PREFIX + accountNumber)) {
      return UserProfileResponse.AccountClosureInfo.builder()
          .pending(true)
          .lastStatus("PENDING")
          .build();
    }
    if (account.status() == AccountStatus.CLOSED) {
      return UserProfileResponse.AccountClosureInfo.builder()
          .pending(false)
          .lastStatus("APPROVED")
          .build();
    }
    String declineNote = cacheUtil.getCachedString(DECLINED_KEY_PREFIX + accountNumber);
    if (declineNote != null) {
      return UserProfileResponse.AccountClosureInfo.builder()
          .pending(false)
          .lastStatus("DECLINED")
          .declineNote(declineNote)
          .build();
    }
    return UserProfileResponse.AccountClosureInfo.builder().pending(false).build();
  }

  private void requireNoActiveInvestments(User user) {
    Integer active =
        investmentService.countActiveGoalVestInvestments(user.getId(), user.getCbaCustomerCode());
    if (active == null) {
      throw new BadRequestException(
          MSG_GOALVEST_INVESTMENTS_UNVERIFIED, GOALVEST_INVESTMENTS_UNVERIFIED);
    }
    if (active > 0) {
      throw new BadRequestException(
          MSG_GOALVEST_HAS_ACTIVE_INVESTMENTS, GOALVEST_HAS_ACTIVE_INVESTMENTS);
    }
  }

  private BadRequestException notFound(AccountType accountType) {
    return accountType == AccountType.QUEST_PAY
        ? new BadRequestException(MSG_QUESTPAY_NOT_FOUND, QUESTPAY_NOT_FOUND)
        : new BadRequestException(MSG_GOALVEST_NOT_FOUND, GOALVEST_NOT_FOUND);
  }

  private BadRequestException closurePending(AccountType accountType) {
    return accountType == AccountType.QUEST_PAY
        ? new BadRequestException(MSG_QUESTPAY_CLOSURE_PENDING, QUESTPAY_CLOSURE_PENDING)
        : new BadRequestException(MSG_GOALVEST_CLOSURE_PENDING, GOALVEST_CLOSURE_PENDING);
  }
}

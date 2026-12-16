package com.fundquest.digitalbanking.account.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.kafka.AccountClosureTopics.ACCOUNT_PROTECTION_UPDATE_REQUESTED;
import static com.fundquest.digitalbanking.models.enumeration.AccountType.GOAL_VEST;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fundquest.digitalbanking.account.dto.GoalVestProtectionUpdateRequest;
import com.fundquest.digitalbanking.account.dto.GoalVestProtectionUpdateResponse;
import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.kafka.dto.AccountProtectionUpdateCompletedEvent;
import com.fundquest.digitalbanking.kafka.dto.AccountProtectionUpdateRequestedEvent;
import com.fundquest.digitalbanking.kafka.outbox.OutboxService;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.enumeration.AccountStatus;
import com.fundquest.digitalbanking.onboarding.service.PinValidationService;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccount;
import com.fundquest.digitalbanking.usermanagement.dto.response.UserProfileResponse;
import com.fundquest.digitalbanking.util.RedisCacheUtil;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoalVestProtectionService {

  private static final String PENDING_KEY_PREFIX = "account:protection:pending:";
  private static final String FAILED_KEY_PREFIX = "account:protection:failed:";
  private static final long PENDING_TTL_SECONDS = 24L * 60 * 60;
  private static final long FAILED_TTL_SECONDS = 30L * 24 * 60 * 60;
  private static final String DEFAULT_FAILURE_NOTE = "Account protection update failed";

  private final UserRepository userRepository;
  private final UserAccountResolver userAccountResolver;
  private final PinValidationService pinValidationService;
  private final RedisCacheUtil cacheUtil;
  private final OutboxService outboxService;

  public GoalVestProtectionUpdateResponse requestUpdate(GoalVestProtectionUpdateRequest request) {
    String userId = getCurrentUserId();
    boolean enable = Boolean.TRUE.equals(request.getAccountProtection());

    validateProtectionDates(request);

    ProfileAccount account =
        userAccountResolver
            .findAccount(userId, GOAL_VEST, a -> a.status() == AccountStatus.ACTIVE)
            .filter(a -> a.status() == AccountStatus.ACTIVE && a.accountNumber() != null)
            .orElseThrow(() -> new BadRequestException(MSG_GOALVEST_NOT_FOUND, GOALVEST_NOT_FOUND));

    String pendingKey = PENDING_KEY_PREFIX + account.accountNumber();
    if (cacheUtil.hasKey(pendingKey)) {
      throw new BadRequestException(MSG_GOALVEST_PROTECTION_PENDING, GOALVEST_PROTECTION_PENDING);
    }

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new BadRequestException(MSG_ACCOUNT_NOT_FOUND, ACCOUNT_NOT_FOUND));

    pinValidationService.verifyAndConsume(request.getPinAuthToken(), userId);

    String reason =
        request.getReason() == null || request.getReason().isBlank()
            ? null
            : request.getReason().trim();
    String start = enable ? request.getProtectionStartDate().toString() : null;
    String end = enable ? request.getProtectionEndDate().toString() : null;
    String requestedAt = OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

    outboxService.publish(
        ACCOUNT_PROTECTION_UPDATE_REQUESTED,
        AccountProtectionUpdateRequestedEvent.builder()
            .userId(userId)
            .cbaCustomerCode(user.getCbaCustomerCode())
            .accountId(account.accountId())
            .accountNumber(account.accountNumber())
            .accountName(account.accountName())
            .accountProtection(enable)
            .protectionStartDate(start)
            .protectionEndDate(end)
            .reason(reason)
            .requestedAt(requestedAt)
            .build());

    cacheUtil.cacheString(pendingKey, requestedAt, PENDING_TTL_SECONDS);
    cacheUtil.deleteKey(FAILED_KEY_PREFIX + account.accountNumber());

    log.info(
        "GoalVest protection update requested: userId={} accountNumber={} enable={}",
        userId,
        account.accountNumber(),
        enable);

    return GoalVestProtectionUpdateResponse.builder()
        .accountNumber(account.accountNumber())
        .accountName(account.accountName())
        .accountProtection(enable)
        .protectionStartDate(start)
        .protectionEndDate(end)
        .reason(reason)
        .requestedAt(requestedAt)
        .build();
  }

  private void validateProtectionDates(GoalVestProtectionUpdateRequest request) {
    if (!Boolean.TRUE.equals(request.getAccountProtection())) {
      return;
    }
    LocalDate start = request.getProtectionStartDate();
    LocalDate end = request.getProtectionEndDate();
    if (start == null || end == null) {
      throw new BadRequestException(
          MSG_GOALVEST_PROTECTION_DATES_REQUIRED, GOALVEST_PROTECTION_DATES_REQUIRED);
    }
    if (start.isBefore(LocalDate.now()) || !end.isAfter(start)) {
      throw new BadRequestException(
          MSG_GOALVEST_PROTECTION_DATES_INVALID, GOALVEST_PROTECTION_DATES_INVALID);
    }
  }

  public void completeUpdate(AccountProtectionUpdateCompletedEvent event) {
    String accountNumber = event.getAccountNumber();
    if (accountNumber == null || accountNumber.isBlank()) {
      log.warn("Ignoring protection update completion with no accountNumber");
      return;
    }

    cacheUtil.deleteKey(PENDING_KEY_PREFIX + accountNumber);

    if (!event.isSuccess()) {
      cacheUtil.cacheString(
          FAILED_KEY_PREFIX + accountNumber,
          event.getNote() != null && !event.getNote().isBlank()
              ? event.getNote()
              : DEFAULT_FAILURE_NOTE,
          FAILED_TTL_SECONDS);
      log.info("GoalVest protection update failed: accountNumber={}", accountNumber);
      return;
    }

    cacheUtil.deleteKey(FAILED_KEY_PREFIX + accountNumber);
    log.info(
        "GoalVest protection updated: accountNumber={} enabled={}",
        accountNumber,
        event.isAccountProtection());
  }

  public UserProfileResponse.AccountProtectionInfo getProtectionInfo(ProfileAccount account) {
    if (account == null || account.accountNumber() == null) {
      return UserProfileResponse.AccountProtectionInfo.builder().build();
    }
    String accountNumber = account.accountNumber();
    return UserProfileResponse.AccountProtectionInfo.builder()
        .pending(cacheUtil.hasKey(PENDING_KEY_PREFIX + accountNumber))
        .failureNote(cacheUtil.getCachedString(FAILED_KEY_PREFIX + accountNumber))
        .build();
  }
}

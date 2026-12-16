package com.fundquest.digitalbanking.account.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.models.enumeration.AccountType.GOAL_VEST;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;
import static com.fundquest.kafka.topic.FundquestTopics.ACCOUNT_CREATION_REQUESTED;

import com.fundquest.digitalbanking.account.dto.GoalVestAccountRequest;
import com.fundquest.digitalbanking.account.dto.GoalVestAccountResponse;
import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.kafka.dto.GoalVestAccountRequestedEvent;
import com.fundquest.digitalbanking.kafka.outbox.OutboxService;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.onboarding.service.PinValidationService;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccount;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GoalVestAccountService {

  private final UserRepository userRepository;
  private final UserAccountResolver userAccountResolver;
  private final PinValidationService pinValidationService;
  private final OutboxService outboxService;

  public GoalVestAccountResponse requestGoalVestAccount(GoalVestAccountRequest request) {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new BadRequestException(MSG_ACCOUNT_NOT_FOUND, ACCOUNT_NOT_FOUND));

    if (user.getCbaCustomerId() == null || user.getCbaCustomerCode() == null) {
      throw new BadRequestException(MSG_ACCOUNT_NOT_FOUND, ACCOUNT_NOT_FOUND);
    }

    List<ProfileAccount> existingAccounts = userAccountResolver.findCurrentAccounts(userId);
    if (existingAccounts.stream().anyMatch(a -> a.accountType() == GOAL_VEST)) {
      throw new BadRequestException(MSG_GOALVEST_ALREADY_EXISTS, GOALVEST_ALREADY_EXISTS);
    }

    validateProtectionDates(request);

    pinValidationService.verifyAndConsume(request.getPinAuthToken(), userId);

    String accountName = AccountRequestSupport.accountName(user);
    String purpose = blankToNull(request.getPurpose());
    boolean protectedAccount = request.isAccountProtection();
    String start = protectedAccount ? request.getProtectionStartDate().toString() : null;
    String end = protectedAccount ? request.getProtectionEndDate().toString() : null;

    outboxService.publish(
        ACCOUNT_CREATION_REQUESTED,
        GoalVestAccountRequestedEvent.builder()
            .userId(user.getId())
            .cbaCustomerId(user.getCbaCustomerId())
            .cbaCustomerCode(user.getCbaCustomerCode())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .middleName(user.getMiddleName())
            .phoneNumber(user.getPhoneNumber())
            .accountType(GOAL_VEST.name())
            .tier(AccountRequestSupport.highestTier(existingAccounts).name())
            .accountName(accountName)
            .accountPurpose(purpose)
            .accountProtection(protectedAccount)
            .protectionStartDate(start)
            .protectionEndDate(end)
            .build());

    return GoalVestAccountResponse.builder()
        .accountName(accountName)
        .accountType(GOAL_VEST.name())
        .purpose(purpose)
        .accountProtection(protectedAccount)
        .protectionStartDate(start)
        .protectionEndDate(end)
        .build();
  }

  private void validateProtectionDates(GoalVestAccountRequest request) {
    if (!request.isAccountProtection()) {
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

  private String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }
}

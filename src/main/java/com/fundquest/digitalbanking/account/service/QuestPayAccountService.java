package com.fundquest.digitalbanking.account.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.models.enumeration.AccountType.QUEST_PAY;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;
import static com.fundquest.kafka.topic.FundquestTopics.ACCOUNT_CREATION_REQUESTED;

import com.fundquest.digitalbanking.account.dto.QuestPayAccountRequest;
import com.fundquest.digitalbanking.account.dto.QuestPayAccountResponse;
import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.kafka.dto.QuestPayAccountRequestedEvent;
import com.fundquest.digitalbanking.kafka.outbox.OutboxService;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.onboarding.service.PinValidationService;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccount;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QuestPayAccountService {

  private final UserRepository userRepository;
  private final UserAccountResolver userAccountResolver;
  private final PinValidationService pinValidationService;
  private final OutboxService outboxService;

  public QuestPayAccountResponse requestQuestPayAccount(QuestPayAccountRequest request) {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new BadRequestException(MSG_ACCOUNT_NOT_FOUND, ACCOUNT_NOT_FOUND));

    if (user.getCbaCustomerId() == null || user.getCbaCustomerCode() == null) {
      throw new BadRequestException(MSG_ACCOUNT_NOT_FOUND, ACCOUNT_NOT_FOUND);
    }

    List<ProfileAccount> existingAccounts = userAccountResolver.findCurrentAccounts(userId);
    if (existingAccounts.stream().anyMatch(a -> a.accountType() == QUEST_PAY)) {
      throw new BadRequestException(MSG_QUESTPAY_ALREADY_EXISTS, QUESTPAY_ALREADY_EXISTS);
    }

    pinValidationService.verifyAndConsume(request.getPinAuthToken(), userId);

    outboxService.publish(
        ACCOUNT_CREATION_REQUESTED,
        QuestPayAccountRequestedEvent.builder()
            .userId(user.getId())
            .cbaCustomerId(user.getCbaCustomerId())
            .cbaCustomerCode(user.getCbaCustomerCode())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .middleName(user.getMiddleName())
            .phoneNumber(user.getPhoneNumber())
            .accountType(QUEST_PAY.name())
            .tier(AccountRequestSupport.highestTier(existingAccounts).name())
            .build());

    return QuestPayAccountResponse.builder()
        .accountName(AccountRequestSupport.accountName(user))
        .accountType(QUEST_PAY.name())
        .build();
  }
}

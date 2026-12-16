package com.fundquest.digitalbanking.account.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.MSG_USER_NOT_FOUND;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.USER_NOT_FOUND;

import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.gateway.CbaAccountStatementGateway;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.entity.UserAddress;
import com.fundquest.digitalbanking.notification.NotificationServiceClient;
import com.fundquest.digitalbanking.repository.UserAddressRepository;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.util.SecurityUtil;
import com.middleware.cba.client.generated.model.AccountStatementData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountStatementService {

  private final CbaAccountStatementGateway statementGateway;
  private final UserAccountResolver userAccountResolver;
  private final UserRepository userRepository;
  private final UserAddressRepository userAddressRepository;
  private final NotificationServiceClient notificationServiceClient;

  public void sendStatementByEmail(String startDate, String endDate) {
    String userId = SecurityUtil.getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    String accountNumber = resolveAccountNumber(user);

    AccountStatementData data =
        statementGateway.getAccountStatement(accountNumber, startDate, endDate);

    String addressLine1 = "";
    String addressLine2 = "";
    UserAddress userAddress = userAddressRepository.findByUserId(user.getId()).orElse(null);
    if (userAddress != null) {
      addressLine1 = userAddress.getAddress() != null ? userAddress.getAddress() : "";
      addressLine2 =
          (userAddress.getLga() != null ? userAddress.getLga() : "")
              + ", "
              + (userAddress.getState() != null ? userAddress.getState() : "");
    }

    notificationServiceClient.sendAccountStatement(
        user.getEmail(), addressLine1, addressLine2, data);

    log.info(
        "Account statement notification dispatched for {} period {} - {}",
        user.getEmail(),
        startDate,
        endDate);
  }

  private String resolveAccountNumber(User user) {
    return userAccountResolver.requirePrimaryAccountNumber(user.getId());
  }
}

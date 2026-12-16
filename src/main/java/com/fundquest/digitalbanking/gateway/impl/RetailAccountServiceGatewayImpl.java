package com.fundquest.digitalbanking.gateway.impl;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.ACCOUNT_PROFILE_SOURCE_FAILURE;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.MSG_PROFILE_ACCOUNTS_UNAVAILABLE;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fundquest.digitalbanking.exception.DigitalBankingException;
import com.fundquest.digitalbanking.gateway.RetailAccountServiceGateway;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fundquest.account.client.AccountClient;
import org.fundquest.account.client.generated.model.Account;
import org.fundquest.account.client.generated.model.ApiResponseDTOListAccount;
import org.fundquest.account.client.generated.model.ApiResponseDTOMiddlewareCustomerResponse;
import org.fundquest.account.client.generated.model.MiddlewareCustomerResponse;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class RetailAccountServiceGatewayImpl implements RetailAccountServiceGateway {

  private final AccountClient accountClient;
  private final ObjectMapper objectMapper;

  @Override
  public MiddlewareCustomerResponse getCustomerByAccountNumber(String accountNumber) {
    ApiResponseDTOMiddlewareCustomerResponse response =
        accountClient.getCustomerByAccountNumber(accountNumber);
    return response.getData();
  }

  @Override
  public List<Account> getAccountsByCustomerId(String customerId) {
    ApiResponseDTOListAccount response = accountClient.getAccountsByCustomerId(customerId, null);
    if (response == null || response.getData() == null) {
      return List.of();
    }
    try {
      return objectMapper.convertValue(response.getData(), new TypeReference<List<Account>>() {});
    } catch (Exception e) {
      log.error("Failed to deserialize accounts for customerId {}: {}", customerId, e.getMessage());
      return List.of();
    }
  }

  @Override
  public List<Account> getAccountsByCbaCustomerCode(String cbaCustomerCode) {

    ApiResponseDTOListAccount response =
        accountClient.getAccountsByCbaCustomerCode(cbaCustomerCode);

    if (response == null
        || !Boolean.TRUE.equals(response.isSuccess())
        || response.getData() == null) {
      throw profileAccountLookupFailure();
    }

    try {
      List<Account> accounts =
          objectMapper.convertValue(response.getData(), new TypeReference<List<Account>>() {});

      if (accounts == null || accounts.stream().anyMatch(Objects::isNull)) {
        throw profileAccountLookupFailure();
      }

      return List.copyOf(accounts);
    } catch (IllegalArgumentException exception) {
      throw new DigitalBankingException(
          MSG_PROFILE_ACCOUNTS_UNAVAILABLE, ACCOUNT_PROFILE_SOURCE_FAILURE, exception);
    }
  }

  private DigitalBankingException profileAccountLookupFailure() {
    return new DigitalBankingException(
        MSG_PROFILE_ACCOUNTS_UNAVAILABLE, ACCOUNT_PROFILE_SOURCE_FAILURE);
  }
}

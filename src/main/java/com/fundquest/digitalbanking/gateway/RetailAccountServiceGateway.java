package com.fundquest.digitalbanking.gateway;

import java.util.List;
import org.fundquest.account.client.generated.model.Account;
import org.fundquest.account.client.generated.model.MiddlewareCustomerResponse;

public interface RetailAccountServiceGateway {

  MiddlewareCustomerResponse getCustomerByAccountNumber(String accountNumber);

  List<Account> getAccountsByCustomerId(String customerId);

  List<Account> getAccountsByCbaCustomerCode(String cbaCustomerCode);
}

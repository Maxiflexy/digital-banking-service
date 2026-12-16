package com.fundquest.digitalbanking.gateway.impl;

import com.fundquest.digitalbanking.gateway.CbaAccountStatementGateway;
import com.middleware.cba.client.CbaMiddlewareClient;
import com.middleware.cba.client.generated.model.AccountStatementApiResponse;
import com.middleware.cba.client.generated.model.AccountStatementData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@Slf4j
public class CbaAccountStatementGatewayImpl implements CbaAccountStatementGateway {

  private final CbaMiddlewareClient cbaMiddlewareClient;

  @Override
  public AccountStatementData getAccountStatement(
      String accountNumber, String startDate, String endDate) {
    log.debug(
        "Fetching account statement accountNumber={} startDate={} endDate={}",
        accountNumber,
        startDate,
        endDate);
    AccountStatementApiResponse response =
        cbaMiddlewareClient.getAccountStatement(accountNumber, startDate, endDate);
    return response.getData();
  }
}

package com.fundquest.digitalbanking.gateway;

import com.middleware.cba.client.generated.model.AccountStatementData;

public interface CbaAccountStatementGateway {

  AccountStatementData getAccountStatement(String accountNumber, String startDate, String endDate);
}

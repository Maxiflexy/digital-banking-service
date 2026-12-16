package com.fundquest.digitalbanking.notification;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class InvestmentStatementEmailPayload {
  String recipient;
  String accountHolderName;
  String accountNumber;
  String statementReference;
  String planName;
  String fromDate;
  String toDate;
  String addressLine1;
  String addressLine2;
  BigDecimal currentPortfolioBalance;
  BigDecimal interestAccrued;
  BigDecimal charges;
  BigDecimal openingPrincipal;
  List<InvestmentStatementLinePayload> lines;
}

package com.fundquest.digitalbanking.notification;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class InvestmentStatementLinePayload {
  String date;

  /** CONTRIBUTION, TOP_UP, EARNINGS, PARTIAL_WITHDRAWAL or FULL_LIQUIDATION. */
  String type;

  BigDecimal openingPrincipal;
  BigDecimal amount;
  BigDecimal interest;
  BigDecimal withholdingTax;
  BigDecimal charges;
  BigDecimal netInterest;
  BigDecimal principalRepaid;
  BigDecimal closingPrincipal;
  String reference;
}

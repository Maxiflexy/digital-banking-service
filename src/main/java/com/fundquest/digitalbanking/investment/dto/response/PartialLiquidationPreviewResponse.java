package com.fundquest.digitalbanking.investment.dto.response;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PartialLiquidationPreviewResponse {
  String investmentId;
  String planName;
  String productName;
  BigDecimal currentPrincipal;
  BigDecimal liquidationAmount;
  boolean eligible;
  BigDecimal accruedInterestAtLiquidation;
  BigDecimal remainingPrincipal;
  BigDecimal remainingProjectedInterest;
  BigDecimal fees;
  BigDecimal withholdingTax;
  BigDecimal withholdingTaxRate;
  BigDecimal interestAtMaturity;
  BigDecimal interestRate;
  String maturityDate;
  Integer remainingDays;
  BigDecimal newMaturityAmount;
  String referenceToken;
}

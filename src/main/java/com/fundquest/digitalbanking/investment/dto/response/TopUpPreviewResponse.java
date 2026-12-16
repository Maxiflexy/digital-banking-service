package com.fundquest.digitalbanking.investment.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TopUpPreviewResponse {

  String investmentId;
  String planName;
  String productName;
  BigDecimal currentBalance;
  BigDecimal topUpAmount;
  BigDecimal newPrincipalAmount;
  Integer currentTenorDays;
  Integer remainingDays;
  LocalDate maturityDate;
  BigDecimal interestRate;
  BigDecimal withholdingTaxRate;
  BigDecimal projectedGrossInterest;
  BigDecimal taxDeducted;
  BigDecimal projectedNetInterest;
  BigDecimal totalMaturityAmount;
  String referenceToken;
}

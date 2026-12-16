package com.fundquest.digitalbanking.investment.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FullLiquidationPreviewResponse {
  String investmentId;
  String planName;
  String productName;
  BigDecimal principal;
  BigDecimal earnedGrossInterest;
  BigDecimal totalInterestAccrued;
  BigDecimal penalRate;
  BigDecimal penalAmount;
  BigDecimal whtRate;
  BigDecimal whtAmount;
  BigDecimal netPayout;
  Integer remainingDays;
  LocalDate maturityDate;
  String referenceToken;
}

package com.fundquest.digitalbanking.gateway.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PartialLiquidationRequest {
  String dealId;
  String mmDealId;
  String cpId;
  BigDecimal liquidationAmount;
  BigDecimal remainingPrincipal;
  BigDecimal interestAmount;
  BigDecimal maturityAmount;
  BigDecimal interestArchived;
  BigDecimal penalRate;
  BigDecimal whtRate;
  int tenor;
  BigDecimal interestRate;
  String settlementAccount;
  String effectiveDate;
  String maturityDate;
  String remark;
}

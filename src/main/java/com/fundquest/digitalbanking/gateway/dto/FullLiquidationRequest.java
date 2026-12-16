package com.fundquest.digitalbanking.gateway.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FullLiquidationRequest {
  String dealId;
  String mmDealId;
  String cpId;
  BigDecimal interestAmount;
  BigDecimal maturityAmount;
  BigDecimal interestArchived;
  BigDecimal penalRate;
  BigDecimal penalAmount;
  BigDecimal whtRate;
  BigDecimal whtAmount;
  int tenor;
  BigDecimal interestRate;
  String settlementAccount;
  String effectiveDate;
  String maturityDate;
  String remark;
}

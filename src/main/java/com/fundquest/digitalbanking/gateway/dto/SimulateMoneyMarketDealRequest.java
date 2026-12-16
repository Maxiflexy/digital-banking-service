package com.fundquest.digitalbanking.gateway.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SimulateMoneyMarketDealRequest {
  String mmDealId;
  String cpId;
  BigDecimal principalAmount;
  int tenor;
  BigDecimal interestRate;
  String settlementAccount;
  String terminateAcctNo;
  String remark;
  boolean autoRollover;
}

package com.fundquest.digitalbanking.gateway.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TopUpMoneyMarketDealRequest {
  String dealId;
  String mmDealId;
  String customerId;
  BigDecimal topUpAmount;
  String debitAccountNumber;
  int additionalTenorDays;
  BigDecimal interestRate;
  boolean enableFrequency;
  int frequencyValue;
  String firstPaymentDate;
  String dealCreatedBy;
  boolean autoRollover;
  int autoRolloverType;
  String remark;
}

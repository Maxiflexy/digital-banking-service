package com.fundquest.digitalbanking.gateway.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CreateMoneyMarketDealRequest {
  String cpId;
  String mmDealId;
  BigDecimal principalAmount;
  String effectiveDate;
  int tenor;
  BigDecimal interestRate;
  String settlementAccount;
  String terminateAcctNo;
  String remark;
  String dealCreatedBy;
  boolean autoRollover;
  int autoRolloverType;
  boolean enableFrequency;
  int frequencyValue;
  String firstPaymentDate;
  BigDecimal maturityAmount;
  BigDecimal interestAmount;
  String maturityDate;
  BigDecimal taxCharge;
  BigDecimal charge;
  BigDecimal discount;
  BigDecimal discountValue;
  BigDecimal effectiveYield;
  boolean allowRate;
  boolean allowTenor;
  // Backoffice-specific fields (optional)
  String destinationLedger;
  String accountOfficerCode;
  String accountOfficerId;
  String accountOfficer;
  String introducerCode;
}

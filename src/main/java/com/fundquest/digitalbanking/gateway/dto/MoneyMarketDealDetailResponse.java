package com.fundquest.digitalbanking.gateway.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MoneyMarketDealDetailResponse {
  String dealId;
  String productName;
  String productCode;
  String customerCode;
  String customerName;
  BigDecimal principalAmount;
  BigDecimal interestAmount;
  BigDecimal maturityAmount;
  BigDecimal interestRate;
  Integer tenor;
  String effectiveDate;
  String maturityDate;
  String ref;
  Boolean dealApproved;
  Integer mDealStatusId;
  String remark;
  String settlementAccount;
}

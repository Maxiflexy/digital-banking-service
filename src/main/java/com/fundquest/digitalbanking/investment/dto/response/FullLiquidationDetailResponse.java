package com.fundquest.digitalbanking.investment.dto.response;

import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import com.fundquest.digitalbanking.investment.enumeration.LiquidationRequestStatus;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FullLiquidationDetailResponse {
  String investmentId;
  String planName;
  BigDecimal principalAmount;
  BigDecimal netPayout;
  InvestmentStatus status;
  String requestId;
  LiquidationRequestStatus requestStatus;
}

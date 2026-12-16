package com.fundquest.digitalbanking.investment.dto.response;

import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import com.fundquest.digitalbanking.investment.enumeration.LiquidationRequestStatus;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PartialLiquidationDetailResponse {
  String investmentId;
  String planName;
  BigDecimal liquidationAmount;
  BigDecimal newPrincipalAmount;
  InvestmentStatus status;
  String requestId;
  LiquidationRequestStatus requestStatus;
}

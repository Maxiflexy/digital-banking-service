package com.fundquest.digitalbanking.investment.dto.response;

import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TopUpDetailResponse {

  String investmentId;
  String planName;
  BigDecimal topUpAmount;
  BigDecimal newPrincipalAmount;
  BigDecimal currentAccruedInterest;
  InvestmentStatus status;
}

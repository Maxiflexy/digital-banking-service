package com.fundquest.digitalbanking.investment.dto.response;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MaxWithdrawalResponse {
  String investmentId;
  String planName;
  String productName;
  BigDecimal currentPrincipal;
  BigDecimal minimumRequiredBalance;
  BigDecimal maximumWithdrawableAmount;
}

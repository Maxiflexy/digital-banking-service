package com.fundquest.digitalbanking.investment.dto.response;

import com.fundquest.digitalbanking.investment.enumeration.LiquidationRequestStatus;
import com.fundquest.digitalbanking.investment.enumeration.LiquidationType;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LiquidationRequestInfo {
  String requestId;
  LiquidationType type;
  LiquidationRequestStatus status;
  BigDecimal amount;
  String failureReason;
  OffsetDateTime requestedAt;
  OffsetDateTime resolvedAt;
}

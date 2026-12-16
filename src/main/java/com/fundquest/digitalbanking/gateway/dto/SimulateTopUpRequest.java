package com.fundquest.digitalbanking.gateway.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SimulateTopUpRequest {
  private String dealId;
  private BigDecimal topUpAmount;
}

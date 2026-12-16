package com.fundquest.digitalbanking.gateway.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FullLiquidationSimulationResponse {
  private String status;
  private String message;
  private String dealId;
  private BigDecimal principal;
  private BigDecimal accruedGrossInterest;
  private BigDecimal totalInterestAccrued;
  private BigDecimal penalRate;
  private BigDecimal penalAmount;
  private BigDecimal whtRate;
  private BigDecimal whtAmount;
  private BigDecimal netPayout;
  private Integer remainingDays;
  private String maturityDate;
}

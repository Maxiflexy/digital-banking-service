package com.fundquest.digitalbanking.gateway.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PartialWithdrawalResponse {
  private String status;
  private String message;
  private boolean eligible;
  private BigDecimal currentPrincipal;
  private BigDecimal accruedInterestAtLiquidation;
  private BigDecimal remainingPrincipal;
  private BigDecimal remainingProjectedInterest;
  private BigDecimal fees;
  private BigDecimal withholdingTax;
  private BigDecimal interestAtMaturity;
  private BigDecimal interestRate;
  private String maturityDate;
  private Integer remainingDays;
}

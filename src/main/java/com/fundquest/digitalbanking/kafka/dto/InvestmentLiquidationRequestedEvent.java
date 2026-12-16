package com.fundquest.digitalbanking.kafka.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

/** Carries everything backoffice needs to call the CBA liquidation endpoint after approval. */
@Data
@Builder
public class InvestmentLiquidationRequestedEvent {
  private String requestId;
  private String liquidationType;
  private String userId;
  private String investmentId;
  private String productType;
  private String planName;
  private String dealId;
  private String customerId;

  /** Partial liquidation only. */
  private BigDecimal withdrawalAmount;

  /** Credit account for a full liquidation, terminate account for a partial one. */
  private String settlementAccount;

  private String effectiveDate;
  private String initiatedBy;
  private String remark;
  private String requestedAt;
}

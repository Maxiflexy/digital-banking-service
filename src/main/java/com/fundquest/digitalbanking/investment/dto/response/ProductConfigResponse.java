package com.fundquest.digitalbanking.investment.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductConfigResponse {

  private String id;
  private String mmDealId;
  private String productName;
  private String pccode;
  private BigDecimal interestRate;
  private BigDecimal withholdingTaxRate;
  private BigDecimal penalRate;
  private BigDecimal minAmount;
  private BigDecimal maxAmount;
  private Integer minTenorDays;
  private Integer maxTenorDays;
  private Boolean isActive;
  private OffsetDateTime createdAt;
  private OffsetDateTime updatedAt;
  private String createdBy;
}

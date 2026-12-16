package com.fundquest.digitalbanking.vas.dto.response;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VasMetricsRow {

  private String billType;
  private String month;
  private String status;
  private long count;
  private BigDecimal totalValue;
  private BigDecimal providerCost;
}

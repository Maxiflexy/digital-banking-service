package com.fundquest.digitalbanking.vas.repository;

import java.math.BigDecimal;

public interface VasMonthlyMetricsProjection {
  String getMonth();

  String getStatus();

  long getCnt();

  BigDecimal getTotalValue();

  BigDecimal getProviderCost();
}

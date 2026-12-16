package com.fundquest.digitalbanking.vas.repository;

import java.math.BigDecimal;

public interface VasMetricsProjection {
  String getBillType();

  String getStatus();

  long getCnt();

  BigDecimal getTotalValue();

  BigDecimal getProviderCost();
}

package com.fundquest.digitalbanking.gateway.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SimulateMoneyMarketDealResponse {
  private String effectiveDate;
  private BigDecimal grossInterestAmount;
  private BigDecimal withholdingTaxRate;
  private BigDecimal withholdingTaxAmount;
  private BigDecimal netInterestAmount;
  private BigDecimal maturityAmount;
  private String maturityDate;
  private BigDecimal discount;
  private BigDecimal effectiveYield;
}

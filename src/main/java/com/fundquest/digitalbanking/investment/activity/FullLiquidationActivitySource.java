package com.fundquest.digitalbanking.investment.activity;

import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FullLiquidationActivitySource implements ActivitySource {

  private static final String STATUS_SUCCESS = "SUCCESS";

  @Override
  public String name() {
    return "full-liquidation";
  }

  @Override
  public List<ActivityEntry> fetch(FixedDepositInvestment investment) {
    if (investment.getStatus() != InvestmentStatus.LIQUIDATED
        || investment.getLiquidationDate() == null) {
      return List.of();
    }
    return List.of(
        ActivityEntry.builder()
            .date(investment.getLiquidationDate())
            .type(ActivityType.FULL_LIQUIDATION)
            .amount(investment.getLiquidationPayout())
            .balanceAfter(BigDecimal.ZERO)
            .status(STATUS_SUCCESS)
            .build());
  }
}

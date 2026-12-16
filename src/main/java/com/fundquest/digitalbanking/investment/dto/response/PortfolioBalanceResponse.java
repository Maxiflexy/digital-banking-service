package com.fundquest.digitalbanking.investment.dto.response;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PortfolioBalanceResponse {

  private BigDecimal totalPrincipal;
  private BigDecimal totalAccruedInterest;
  private BigDecimal portfolioBalance;
  private boolean hasQuestSave;
  private boolean hasQuestLock;
  private boolean hasInstantPay;
  private boolean hasStableFund;
  private boolean hasGoalVest;
}

package com.fundquest.digitalbanking.investment.activity;

import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.entity.InvestmentPartialWithdrawal;
import com.fundquest.digitalbanking.investment.repository.InvestmentPartialWithdrawalRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PartialWithdrawalActivitySource implements ActivitySource {

  private static final String STATUS_SUCCESS = "SUCCESS";

  private final InvestmentPartialWithdrawalRepository withdrawalRepository;

  @Override
  public String name() {
    return "partial-withdrawals";
  }

  @Override
  public List<ActivityEntry> fetch(FixedDepositInvestment investment) {
    return withdrawalRepository.findByInvestmentId(investment.getId()).stream()
        .map(this::toEntry)
        .toList();
  }

  private ActivityEntry toEntry(InvestmentPartialWithdrawal withdrawal) {
    return ActivityEntry.builder()
        .date(withdrawal.getWithdrawalDate())
        .type(ActivityType.PARTIAL_WITHDRAWAL)
        .amount(withdrawal.getAmount())
        .balanceAfter(withdrawal.getPrincipalAfter())
        .status(STATUS_SUCCESS)
        .reference(withdrawal.getReference())
        .build();
  }
}

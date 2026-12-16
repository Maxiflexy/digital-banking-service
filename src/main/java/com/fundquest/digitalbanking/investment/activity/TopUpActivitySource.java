package com.fundquest.digitalbanking.investment.activity;

import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.entity.InvestmentTopUp;
import com.fundquest.digitalbanking.investment.repository.InvestmentTopUpRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TopUpActivitySource implements ActivitySource {

  private static final String STATUS_SUCCESS = "SUCCESS";

  private final InvestmentTopUpRepository topUpRepository;

  @Override
  public String name() {
    return "top-ups";
  }

  @Override
  public List<ActivityEntry> fetch(FixedDepositInvestment investment) {
    return topUpRepository.findByInvestmentId(investment.getId()).stream()
        .map(this::toEntry)
        .toList();
  }

  private ActivityEntry toEntry(InvestmentTopUp topUp) {
    return ActivityEntry.builder()
        .date(topUp.getTopUpDate())
        .type(ActivityType.TOP_UP)
        .amount(topUp.getAmount())
        .balanceAfter(topUp.getPrincipalAfter())
        .status(STATUS_SUCCESS)
        .reference(topUp.getReference())
        .build();
  }
}

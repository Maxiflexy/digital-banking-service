package com.fundquest.digitalbanking.investment.activity;

import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.entity.GoalvestContributionRun;
import com.fundquest.digitalbanking.investment.repository.GoalvestContributionPlanRepository;
import com.fundquest.digitalbanking.investment.repository.GoalvestContributionRunRepository;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MissedContributionActivitySource implements ActivitySource {

  private static final String STATUS_MISSED = "MISSED";
  private static final String STATUS_FAILED = "FAILED";

  private final GoalvestContributionPlanRepository planRepository;
  private final GoalvestContributionRunRepository runRepository;

  @Override
  public String name() {
    return "missed-contributions";
  }

  @Override
  public List<ActivityEntry> fetch(FixedDepositInvestment investment) {
    return planRepository
        .findByInvestmentId(investment.getId())
        .map(
            plan ->
                runRepository
                    .findByPlanIdAndStatusIn(plan.getId(), List.of(STATUS_MISSED, STATUS_FAILED))
                    .stream()
                    .map(this::toEntry)
                    .toList())
        .orElse(List.of());
  }

  private ActivityEntry toEntry(GoalvestContributionRun run) {
    String month =
        run.getScheduledDate().getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
            + " "
            + run.getScheduledDate().getYear();
    return ActivityEntry.builder()
        .date(run.getScheduledDate())
        .type(ActivityType.MISSED_CONTRIBUTION)
        .amount(run.getAmount())
        .status(STATUS_MISSED)
        .description(month + " contribution was not made")
        .build();
  }
}

package com.fundquest.digitalbanking.investment.dto.response;

import com.fundquest.digitalbanking.investment.enumeration.ContributionFrequency;
import com.fundquest.digitalbanking.investment.enumeration.GoalvestPlanStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class GoalvestPlanInfo {
  BigDecimal targetAmount;
  BigDecimal contributionAmount;
  ContributionFrequency frequency;
  LocalDate startDate;
  LocalDate endDate;
  LocalDate nextContributionDate;
  GoalvestPlanStatus status;
  int successfulContributions;
  int missedContributions;

  /** First payment plus every successful recurring contribution. */
  BigDecimal totalSaved;
}

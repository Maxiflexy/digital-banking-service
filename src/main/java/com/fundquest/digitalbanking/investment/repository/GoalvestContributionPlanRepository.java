package com.fundquest.digitalbanking.investment.repository;

import com.fundquest.digitalbanking.investment.entity.GoalvestContributionPlan;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoalvestContributionPlanRepository
    extends JpaRepository<GoalvestContributionPlan, String> {

  Optional<GoalvestContributionPlan> findByInvestmentId(String investmentId);

  List<GoalvestContributionPlan> findByInvestmentIdIn(Collection<String> investmentIds);
}

package com.fundquest.digitalbanking.investment.repository;

import com.fundquest.digitalbanking.investment.entity.GoalvestContributionRun;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoalvestContributionRunRepository
    extends JpaRepository<GoalvestContributionRun, String> {

  List<GoalvestContributionRun> findByPlanIdAndStatusIn(String planId, Collection<String> statuses);
}

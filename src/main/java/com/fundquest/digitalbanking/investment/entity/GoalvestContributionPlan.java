package com.fundquest.digitalbanking.investment.entity;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.investment.enumeration.ContributionFrequency;
import com.fundquest.digitalbanking.investment.enumeration.GoalvestPlanStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

/**
 * Recurring top-up schedule for a GOAL_VEST investment. The fundquest-job-service reads and
 * advances this table; keep the column contract in sync with its mirror entity.
 */
@Entity
@Table(name = "goalvest_contribution_plan")
@Getter
@Setter
@SQLRestriction("deleted = false")
public class GoalvestContributionPlan extends BaseEntity {

  @Column(name = "investment_id", nullable = false, length = 26)
  private String investmentId;

  @Column(name = "user_id", nullable = false, length = 26)
  private String userId;

  @Column(name = "contribution_amount", nullable = false, precision = 19, scale = 4)
  private BigDecimal contributionAmount;

  @Column(name = "target_amount", nullable = false, precision = 19, scale = 4)
  private BigDecimal targetAmount;

  @Enumerated(EnumType.STRING)
  @Column(name = "frequency", nullable = false, length = 10)
  private ContributionFrequency frequency;

  @Column(name = "start_date", nullable = false)
  private LocalDate startDate;

  @Column(name = "end_date", nullable = false)
  private LocalDate endDate;

  @Column(name = "next_run_date")
  private LocalDate nextRunDate;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  private GoalvestPlanStatus status = GoalvestPlanStatus.ACTIVE;

  @Column(name = "missed_count", nullable = false)
  private int missedCount = 0;

  @Column(name = "successful_count", nullable = false)
  private int successfulCount = 0;

  @Column(name = "total_contributed", nullable = false, precision = 19, scale = 4)
  private BigDecimal totalContributed = BigDecimal.ZERO;
}

package com.fundquest.digitalbanking.investment.entity;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "goalvest_contribution_run")
@Getter
@Setter
@SQLRestriction("deleted = false")
public class GoalvestContributionRun extends BaseEntity {

  @Column(name = "plan_id", nullable = false, length = 26)
  private String planId;

  @Column(name = "scheduled_date", nullable = false)
  private LocalDate scheduledDate;

  @Column(name = "amount", nullable = false, precision = 19, scale = 4)
  private BigDecimal amount;

  @Column(name = "status", nullable = false, length = 15)
  private String status;

  @Column(name = "attempt_count", nullable = false)
  private int attemptCount;

  @Column(name = "cba_reference", length = 200)
  private String cbaReference;

  @Column(name = "failure_reason", length = 500)
  private String failureReason;

  @Column(name = "executed_at")
  private OffsetDateTime executedAt;
}

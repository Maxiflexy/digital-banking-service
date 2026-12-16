package com.fundquest.digitalbanking.investment.entity;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "fixed_deposit_interest_accrual")
@Getter
@Setter
@SQLRestriction("deleted = false")
public class FixedDepositInterestAccrual extends BaseEntity {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "investment_id", nullable = false)
  private FixedDepositInvestment investment;

  @Column(name = "accrual_date", nullable = false)
  private LocalDate accrualDate;

  @Column(name = "daily_interest", nullable = false, precision = 19, scale = 4)
  private BigDecimal dailyInterest;

  @Column(name = "tax_deducted", nullable = false, precision = 19, scale = 4)
  private BigDecimal taxDeducted;

  @Column(name = "net_daily_interest", nullable = false, precision = 19, scale = 4)
  private BigDecimal netDailyInterest;

  @Column(name = "running_total", nullable = false, precision = 19, scale = 4)
  private BigDecimal runningTotal;
}

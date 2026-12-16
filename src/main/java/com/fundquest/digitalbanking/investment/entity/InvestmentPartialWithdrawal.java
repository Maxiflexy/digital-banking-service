package com.fundquest.digitalbanking.investment.entity;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "investment_partial_withdrawal")
@Getter
@Setter
@SQLRestriction("deleted = false")
public class InvestmentPartialWithdrawal extends BaseEntity {

  @Column(name = "investment_id", nullable = false, length = 26)
  private String investmentId;

  @Column(name = "user_id", nullable = false, length = 26)
  private String userId;

  @Column(name = "amount", nullable = false, precision = 19, scale = 4)
  private BigDecimal amount;

  @Column(name = "principal_after", precision = 19, scale = 4)
  private BigDecimal principalAfter;

  @Column(name = "fees", precision = 19, scale = 4)
  private BigDecimal fees;

  @Column(name = "withholding_tax", precision = 19, scale = 4)
  private BigDecimal withholdingTax;

  @Column(name = "reference", length = 200)
  private String reference;

  @Column(name = "withdrawal_date", nullable = false)
  private LocalDate withdrawalDate;
}

package com.fundquest.digitalbanking.investment.entity;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentProductType;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import com.fundquest.digitalbanking.investment.enumeration.PaymentFrequency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "fixed_deposit_investment")
@Getter
@Setter
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE fixed_deposit_investment SET deleted = true WHERE id=? AND version=?")
public class FixedDepositInvestment extends BaseEntity {

  @Column(name = "user_id", nullable = false, length = 26)
  private String userId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_config_id", nullable = false)
  private FixedDepositProductConfig productConfig;

  @Column(name = "cp_id", nullable = false, length = 50)
  private String cpId;

  @Column(name = "deal_id", length = 100)
  private String dealId;

  @Column(name = "investment_id", length = 100)
  private String investmentId;

  @Column(name = "cba_transaction_reference", length = 200)
  private String cbaTransactionReference;

  @Column(name = "core_banking_ref", length = 200)
  private String coreBankingRef;

  @Column(name = "plan_name", nullable = false, length = 100)
  private String planName;

  @Column(name = "emoji", length = 50)
  private String emoji;

  @Column(name = "color", length = 7)
  private String color;

  @Column(name = "settlement_account", nullable = false, length = 20)
  private String settlementAccount;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 30)
  private InvestmentStatus status = InvestmentStatus.PENDING_APPROVAL;

  @Column(name = "auto_rollover", nullable = false)
  private boolean autoRollover = false;

  @Column(name = "interest_at_maturity", nullable = false)
  private boolean interestAtMaturity = false;

  @Enumerated(EnumType.STRING)
  @Column(name = "product_type", nullable = false, length = 20)
  private InvestmentProductType productType;

  @Column(name = "upfront_interest_paid", precision = 19, scale = 4)
  private BigDecimal upfrontInterestPaid;

  @Enumerated(EnumType.STRING)
  @Column(name = "payment_frequency", length = 20)
  private PaymentFrequency paymentFrequency;

  @Column(name = "last_synced_at")
  private OffsetDateTime lastSyncedAt;

  @Column(name = "maturity_date")
  private LocalDate maturityDate;

  @Column(name = "principal_amount", precision = 19, scale = 4)
  private BigDecimal principalAmount;

  @Column(name = "interest_rate", precision = 7, scale = 4)
  private BigDecimal interestRate;

  @Column(name = "initial_principal_amount", precision = 19, scale = 4)
  private BigDecimal initialPrincipalAmount;

  @Column(name = "start_date")
  private LocalDate startDate;

  @Column(name = "liquidation_date")
  private LocalDate liquidationDate;

  @Column(name = "liquidation_payout", precision = 19, scale = 4)
  private BigDecimal liquidationPayout;

  @Column(name = "liquidation_penal_amount", precision = 19, scale = 4)
  private BigDecimal liquidationPenalAmount;

  @Column(name = "liquidation_wht_amount", precision = 19, scale = 4)
  private BigDecimal liquidationWhtAmount;
}

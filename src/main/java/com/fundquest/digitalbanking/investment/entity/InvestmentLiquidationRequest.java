package com.fundquest.digitalbanking.investment.entity;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.investment.enumeration.LiquidationRequestStatus;
import com.fundquest.digitalbanking.investment.enumeration.LiquidationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "investment_liquidation_request")
@Getter
@Setter
@SQLRestriction("deleted = false")
public class InvestmentLiquidationRequest extends BaseEntity {

  @Column(name = "investment_id", nullable = false, length = 26)
  private String investmentId;

  @Column(name = "user_id", nullable = false, length = 26)
  private String userId;

  @Enumerated(EnumType.STRING)
  @Column(name = "liquidation_type", nullable = false, length = 20)
  private LiquidationType type;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  private LiquidationRequestStatus status = LiquidationRequestStatus.PENDING;

  /** Requested withdrawal amount; null for a full liquidation. */
  @Column(name = "amount", precision = 19, scale = 4)
  private BigDecimal amount;

  @Column(name = "failure_reason", length = 500)
  private String failureReason;

  @Column(name = "transaction_reference", length = 200)
  private String transactionReference;

  @Column(name = "resolved_at")
  private OffsetDateTime resolvedAt;
}

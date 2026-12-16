package com.fundquest.digitalbanking.investment.dto.response;

import com.fundquest.digitalbanking.investment.enumeration.InvestmentProductType;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import com.fundquest.digitalbanking.investment.enumeration.PaymentFrequency;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class InvestmentDetailResponse {
  String id;
  String dealId;
  String planName;
  String emoji;
  String color;
  String productName;
  InvestmentProductType productType;
  BigDecimal principalAmount;
  BigDecimal interestRate;
  BigDecimal taxRate;
  Integer tenureDays;
  LocalDate startDate;
  LocalDate maturityDate;
  BigDecimal grossInterest;
  BigDecimal taxDeducted;
  BigDecimal netInterest;
  Boolean interestAtMaturity;
  BigDecimal upfrontInterestPaid;
  BigDecimal accruedInterest;
  BigDecimal maturityAmount;
  String settlementAccount;
  InvestmentStatus status;
  PaymentFrequency paymentFrequency;
  PaymentScheduleInfo paymentSchedule;
  OffsetDateTime createdAt;
  OffsetDateTime lastSyncedAt;
  LocalDate liquidationDate;
  BigDecimal liquidationPayout;
  BigDecimal liquidationPenalAmount;
  BigDecimal liquidationWhtAmount;

  /** Most recent liquidation request, if any. */
  LiquidationRequestInfo liquidationRequest;

  /** True while a partial or full liquidation request awaits approval. */
  boolean liquidationPending;

  /** GOAL_VEST only. */
  GoalvestPlanInfo goalvestPlan;
}

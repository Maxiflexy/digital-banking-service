package com.fundquest.digitalbanking.investment.dto.response;

import com.fundquest.digitalbanking.investment.enumeration.ContributionFrequency;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentProductType;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class InvestmentSummaryResponse {
  String id;
  String dealId;
  String planName;
  String emoji;
  String color;
  String productName;
  InvestmentProductType productType;
  BigDecimal principalAmount;
  BigDecimal interestRate;
  Integer tenureDays;
  LocalDate startDate;
  LocalDate maturityDate;
  BigDecimal grossInterest;
  BigDecimal withholdingTaxAmount;
  BigDecimal netInterest;
  BigDecimal accruedInterestTillDate;
  BigDecimal upfrontInterestPaid;
  BigDecimal maturityAmount;
  InvestmentStatus status;
  OffsetDateTime createdAt;

  /** Most recent liquidation request, if any. */
  LiquidationRequestInfo liquidationRequest;

  // ---- GOAL_VEST only (null for other products) ----

  /** The goal the user is saving towards. */
  BigDecimal targetAmount;

  /**
   * principalAmount (first payment + collected contributions) as a percentage of the target, capped
   * at 100.
   */
  Integer targetProgressPercent;

  BigDecimal contributionAmount;
  ContributionFrequency contributionFrequency;
  LocalDate nextContributionDate;
}

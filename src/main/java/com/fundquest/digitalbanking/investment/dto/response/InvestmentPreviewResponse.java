package com.fundquest.digitalbanking.investment.dto.response;

import com.fundquest.digitalbanking.investment.enumeration.ContributionFrequency;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class InvestmentPreviewResponse {
  String planName;
  String productName;
  BigDecimal principalAmount;
  Integer tenorDays;
  BigDecimal interestRate;
  BigDecimal withholdingTaxRate;
  BigDecimal grossInterest;
  BigDecimal taxDeducted;
  BigDecimal netInterest;
  Boolean interestAtMaturity;
  BigDecimal upfrontInterestPaid;
  BigDecimal maturityAmount;
  LocalDate maturityDate;
  String effectiveDate;
  String settlementAccount;
  String referenceToken;
  BigDecimal discount;
  BigDecimal effectiveYield;

  BigDecimal targetAmount;
  BigDecimal contributionAmount;
  ContributionFrequency contributionFrequency;
  LocalDate startDate;
  LocalDate endDate;
  LocalDate firstContributionDate;
  Integer numberOfContributions;
  BigDecimal totalContributions;
  BigDecimal projectedGrossInterest;
  BigDecimal projectedTaxDeducted;
  BigDecimal projectedNetInterest;
  BigDecimal projectedMaturityAmount;
}

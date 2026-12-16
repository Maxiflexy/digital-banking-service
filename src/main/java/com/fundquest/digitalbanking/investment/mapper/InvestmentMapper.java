package com.fundquest.digitalbanking.investment.mapper;

import com.fundquest.digitalbanking.gateway.dto.CustomerInvestmentsResponse;
import com.fundquest.digitalbanking.gateway.dto.FullLiquidationRequest;
import com.fundquest.digitalbanking.gateway.dto.FullLiquidationSimulationResponse;
import com.fundquest.digitalbanking.gateway.dto.MoneyMarketDealDetailResponse;
import com.fundquest.digitalbanking.gateway.dto.PartialLiquidationRequest;
import com.fundquest.digitalbanking.gateway.dto.PartialWithdrawalResponse;
import com.fundquest.digitalbanking.gateway.dto.TopUpMoneyMarketDealRequest;
import com.fundquest.digitalbanking.investment.dto.InvestmentProjections;
import com.fundquest.digitalbanking.investment.dto.request.InvestmentPreviewRequest;
import com.fundquest.digitalbanking.investment.dto.request.TopUpSubmitRequest;
import com.fundquest.digitalbanking.investment.dto.response.FullLiquidationDetailResponse;
import com.fundquest.digitalbanking.investment.dto.response.FullLiquidationPreviewResponse;
import com.fundquest.digitalbanking.investment.dto.response.InterestBreakdownResponse;
import com.fundquest.digitalbanking.investment.dto.response.InvestmentChartResponse;
import com.fundquest.digitalbanking.investment.dto.response.InvestmentDashboardResponse;
import com.fundquest.digitalbanking.investment.dto.response.InvestmentDetailResponse;
import com.fundquest.digitalbanking.investment.dto.response.InvestmentPreviewResponse;
import com.fundquest.digitalbanking.investment.dto.response.InvestmentSummaryResponse;
import com.fundquest.digitalbanking.investment.dto.response.PartialLiquidationDetailResponse;
import com.fundquest.digitalbanking.investment.dto.response.PartialLiquidationPreviewResponse;
import com.fundquest.digitalbanking.investment.dto.response.TenorOptionResponse;
import com.fundquest.digitalbanking.investment.dto.response.TopUpDetailResponse;
import com.fundquest.digitalbanking.investment.dto.response.TopUpPreviewResponse;
import com.fundquest.digitalbanking.investment.entity.FixedDepositInterestAccrual;
import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.entity.FixedDepositProductConfig;
import com.fundquest.digitalbanking.investment.entity.InvestmentLiquidationRequest;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import com.fundquest.digitalbanking.util.DateUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class InvestmentMapper {

  private static String formatProductName(String name) {
    if (name == null) return null;
    return name.replaceAll("(?<=[a-z])(?=[A-Z])", " ");
  }

  public TenorOptionResponse toTenorOption(FixedDepositProductConfig config) {
    return TenorOptionResponse.builder()
        .label(config.getMinTenorDays() + " Days")
        .interestRate(config.getInterestRate())
        .build();
  }

  public InvestmentPreviewResponse toPreviewResponse(
      InvestmentPreviewRequest request,
      FixedDepositProductConfig config,
      InvestmentProjections proj,
      String settlementAccount,
      String token,
      BigDecimal upfrontInterestPaid,
      Boolean interestAtMaturity,
      BigDecimal maturityAmount,
      LocalDate maturityDate,
      String effectiveDate,
      BigDecimal discount,
      BigDecimal effectiveYield) {
    return InvestmentPreviewResponse.builder()
        .planName(request.getPlanName())
        .productName(formatProductName(config.getProductName()))
        .principalAmount(request.getAmount())
        .tenorDays(request.getTenorDays())
        .interestRate(config.getInterestRate())
        .withholdingTaxRate(config.getWithholdingTaxRate())
        .grossInterest(proj.getGrossInterest())
        .taxDeducted(proj.getTaxDeducted())
        .netInterest(proj.getNetInterest())
        .interestAtMaturity(interestAtMaturity)
        .upfrontInterestPaid(upfrontInterestPaid)
        .maturityAmount(maturityAmount)
        .maturityDate(maturityDate)
        .effectiveDate(effectiveDate)
        .settlementAccount(settlementAccount)
        .referenceToken(token)
        .discount(discount)
        .effectiveYield(effectiveYield)
        .build();
  }

  public TopUpPreviewResponse toTopUpPreviewResponse(
      FixedDepositInvestment investment,
      FixedDepositProductConfig config,
      InvestmentProjections proj,
      BigDecimal currentBalance,
      BigDecimal topUpAmount,
      BigDecimal newPrincipalAmount,
      BigDecimal totalMaturityAmount,
      Integer currentTenorDays,
      Integer remainingDays,
      LocalDate maturityDate,
      String token) {
    return TopUpPreviewResponse.builder()
        .investmentId(investment.getId())
        .planName(investment.getPlanName())
        .productName(formatProductName(config.getProductName()))
        .currentBalance(currentBalance)
        .topUpAmount(topUpAmount)
        .newPrincipalAmount(newPrincipalAmount)
        .currentTenorDays(currentTenorDays)
        .remainingDays(remainingDays)
        .maturityDate(maturityDate)
        .interestRate(config.getInterestRate())
        .withholdingTaxRate(config.getWithholdingTaxRate())
        .projectedGrossInterest(proj.getGrossInterest())
        .taxDeducted(proj.getTaxDeducted())
        .projectedNetInterest(proj.getNetInterest())
        .totalMaturityAmount(totalMaturityAmount)
        .referenceToken(token)
        .build();
  }

  public TopUpDetailResponse toTopUpDetailResponse(
      FixedDepositInvestment investment,
      TopUpSubmitRequest request,
      BigDecimal newPrincipalAmount,
      BigDecimal currentAccruedInterest) {
    return TopUpDetailResponse.builder()
        .investmentId(investment.getId())
        .planName(investment.getPlanName())
        .topUpAmount(request.getTopUpAmount())
        .newPrincipalAmount(newPrincipalAmount)
        .currentAccruedInterest(currentAccruedInterest)
        .status(investment.getStatus())
        .build();
  }

  public TopUpMoneyMarketDealRequest toTopUpDealRequest(
      FixedDepositInvestment investment,
      BigDecimal topUpAmount,
      int additionalTenorDays,
      String dealCreatedBy) {
    return TopUpMoneyMarketDealRequest.builder()
        .dealId(investment.getDealId())
        .mmDealId(investment.getProductConfig().getMmDealId())
        .customerId(investment.getCpId())
        .topUpAmount(topUpAmount)
        .debitAccountNumber(investment.getSettlementAccount())
        .additionalTenorDays(additionalTenorDays)
        .interestRate(investment.getProductConfig().getInterestRate())
        .enableFrequency(false)
        .frequencyValue(0)
        .firstPaymentDate(null)
        .dealCreatedBy(dealCreatedBy)
        .autoRollover(investment.isAutoRollover())
        .autoRolloverType(investment.isAutoRollover() ? 2 : 0)
        .remark(investment.getPlanName())
        .build();
  }

  public PartialLiquidationPreviewResponse toPartialLiquidationPreviewResponse(
      FixedDepositInvestment investment,
      FixedDepositProductConfig config,
      BigDecimal liquidationAmount,
      PartialWithdrawalResponse cbaData,
      String token) {
    BigDecimal remaining = cbaData != null ? cbaData.getRemainingPrincipal() : null;
    BigDecimal projectedInterest = cbaData != null ? cbaData.getRemainingProjectedInterest() : null;
    BigDecimal newMaturityAmount =
        (remaining != null && projectedInterest != null) ? remaining.add(projectedInterest) : null;
    BigDecimal currentPrincipal = cbaData != null ? cbaData.getCurrentPrincipal() : null;
    return PartialLiquidationPreviewResponse.builder()
        .investmentId(investment.getId())
        .planName(investment.getPlanName())
        .productName(formatProductName(config.getProductName()))
        .currentPrincipal(currentPrincipal)
        .liquidationAmount(liquidationAmount)
        .eligible(cbaData != null && cbaData.isEligible())
        .accruedInterestAtLiquidation(
            cbaData != null ? cbaData.getAccruedInterestAtLiquidation() : null)
        .remainingPrincipal(remaining)
        .remainingProjectedInterest(projectedInterest)
        .fees(cbaData != null ? cbaData.getFees() : null)
        .withholdingTax(cbaData != null ? cbaData.getWithholdingTax() : null)
        .withholdingTaxRate(config != null ? config.getWithholdingTaxRate() : null)
        .interestAtMaturity(cbaData != null ? cbaData.getInterestAtMaturity() : null)
        .interestRate(cbaData != null ? cbaData.getInterestRate() : null)
        .maturityDate(cbaData != null ? cbaData.getMaturityDate() : null)
        .remainingDays(cbaData != null ? cbaData.getRemainingDays() : null)
        .newMaturityAmount(newMaturityAmount)
        .referenceToken(token)
        .build();
  }

  public PartialLiquidationDetailResponse toPartialLiquidationDetailResponse(
      FixedDepositInvestment investment, InvestmentLiquidationRequest request) {
    return PartialLiquidationDetailResponse.builder()
        .investmentId(investment.getId())
        .planName(investment.getPlanName())
        .liquidationAmount(request.getAmount())
        .status(investment.getStatus())
        .requestId(request.getId())
        .requestStatus(request.getStatus())
        .build();
  }

  public PartialLiquidationRequest toPartialLiquidationDealRequest(
      FixedDepositInvestment investment,
      BigDecimal liquidationAmount,
      BigDecimal remainingPrincipal,
      InvestmentProjections remainingProj,
      BigDecimal accruedGross,
      int remainingDays,
      LocalDate today,
      BigDecimal interestRate,
      LocalDate maturityDate) {
    return PartialLiquidationRequest.builder()
        .dealId(investment.getDealId())
        .mmDealId(investment.getProductConfig().getMmDealId())
        .cpId(investment.getCpId())
        .liquidationAmount(liquidationAmount)
        .remainingPrincipal(remainingPrincipal)
        .interestAmount(remainingProj.getGrossInterest())
        .maturityAmount(remainingPrincipal.add(remainingProj.getGrossInterest()))
        .interestArchived(accruedGross)
        .penalRate(investment.getProductConfig().getPenalRate())
        .whtRate(investment.getProductConfig().getWithholdingTaxRate())
        .tenor(remainingDays)
        .interestRate(interestRate)
        .settlementAccount(investment.getSettlementAccount())
        .effectiveDate(today + "T00:00:00")
        .maturityDate(maturityDate + "T00:00:00")
        .remark(investment.getPlanName())
        .build();
  }

  public FullLiquidationPreviewResponse toFullLiquidationPreviewResponse(
      FixedDepositInvestment investment,
      FixedDepositProductConfig config,
      FullLiquidationSimulationResponse cbaData,
      String token) {
    return FullLiquidationPreviewResponse.builder()
        .investmentId(investment.getId())
        .planName(investment.getPlanName())
        .productName(formatProductName(config.getProductName()))
        .principal(cbaData != null ? cbaData.getPrincipal() : null)
        .earnedGrossInterest(cbaData != null ? cbaData.getAccruedGrossInterest() : null)
        .totalInterestAccrued(cbaData != null ? cbaData.getTotalInterestAccrued() : null)
        .penalRate(cbaData != null ? cbaData.getPenalRate() : null)
        .penalAmount(cbaData != null ? cbaData.getPenalAmount() : null)
        .whtRate(cbaData != null ? cbaData.getWhtRate() : null)
        .whtAmount(cbaData != null ? cbaData.getWhtAmount() : null)
        .netPayout(cbaData != null ? cbaData.getNetPayout() : null)
        .remainingDays(cbaData != null ? cbaData.getRemainingDays() : null)
        .maturityDate(
            cbaData != null && cbaData.getMaturityDate() != null
                ? DateUtil.parseCbaDate(cbaData.getMaturityDate())
                : null)
        .referenceToken(token)
        .build();
  }

  public FullLiquidationDetailResponse toFullLiquidationDetailResponse(
      FixedDepositInvestment investment, InvestmentLiquidationRequest request) {
    return FullLiquidationDetailResponse.builder()
        .investmentId(investment.getId())
        .planName(investment.getPlanName())
        .principalAmount(investment.getPrincipalAmount())
        .status(investment.getStatus())
        .requestId(request.getId())
        .requestStatus(request.getStatus())
        .build();
  }

  public FullLiquidationRequest toFullLiquidationDealRequest(
      FixedDepositInvestment investment,
      InvestmentProjections fullTenorProj,
      BigDecimal accruedGross,
      BigDecimal penalAmount,
      BigDecimal whtAmount,
      int remainingDays,
      LocalDate today,
      BigDecimal interestRate,
      BigDecimal principalAmount,
      LocalDate maturityDate) {
    return FullLiquidationRequest.builder()
        .dealId(investment.getDealId())
        .mmDealId(investment.getProductConfig().getMmDealId())
        .cpId(investment.getCpId())
        .interestAmount(fullTenorProj.getGrossInterest())
        .maturityAmount(principalAmount.add(fullTenorProj.getGrossInterest()))
        .interestArchived(accruedGross)
        .penalRate(investment.getProductConfig().getPenalRate())
        .penalAmount(penalAmount)
        .whtRate(investment.getProductConfig().getWithholdingTaxRate())
        .whtAmount(whtAmount)
        .tenor(remainingDays)
        .interestRate(interestRate)
        .settlementAccount(investment.getSettlementAccount())
        .effectiveDate(today + "T00:00:00")
        .maturityDate(maturityDate + "T00:00:00")
        .remark(investment.getPlanName())
        .build();
  }

  public InvestmentSummaryResponse toSummaryResponse(
      CustomerInvestmentsResponse.DealEntry deal, FixedDepositInvestment local) {
    LocalDate effectiveDate = DateUtil.parseCbaDate(deal.getEffectiveDate());
    LocalDate maturityDate = DateUtil.parseCbaDate(deal.getMaturityDate());
    InvestmentStatus status = resolveStatus(deal.getDealStatus(), local);
    BigDecimal netInterest =
        (deal.getMaturityAmount() != null && deal.getPrincipalAmount() != null)
            ? deal.getMaturityAmount().subtract(deal.getPrincipalAmount())
            : null;
    return InvestmentSummaryResponse.builder()
        .id(local.getId())
        .dealId(deal.getDealId())
        .planName(local.getPlanName())
        .emoji(local.getEmoji())
        .color(local.getColor())
        .productName(formatProductName(local.getProductConfig().getProductName()))
        .productType(local.getProductType())
        .principalAmount(deal.getPrincipalAmount())
        .interestRate(deal.getInterestRate())
        .tenureDays(deal.getTenor())
        .startDate(effectiveDate)
        .maturityDate(maturityDate)
        .grossInterest(deal.getInterestAmount())
        .withholdingTaxAmount(null)
        .netInterest(netInterest)
        .accruedInterestTillDate(deal.getTotalInterestAccrued())
        .upfrontInterestPaid(local.getUpfrontInterestPaid())
        .maturityAmount(deal.getMaturityAmount())
        .status(status)
        .createdAt(local.getCreatedAt())
        .build();
  }

  public static InvestmentStatus resolveStatus(String cbaStatus, FixedDepositInvestment local) {
    // Terminal states recorded locally take priority — CBA portfolio data can lag behind
    if (local.getStatus() == InvestmentStatus.LIQUIDATED
        || local.getStatus() == InvestmentStatus.MATURED) {
      return local.getStatus();
    }
    if (cbaStatus == null) return local.getStatus();
    return switch (cbaStatus.toLowerCase()) {
      case "active" -> InvestmentStatus.ACTIVE;
      case "matured" -> InvestmentStatus.MATURED;
      case "liquidated" -> InvestmentStatus.LIQUIDATED;
      case "disapproved" -> InvestmentStatus.DISAPPROVED;
      default -> local.getStatus();
    };
  }

  public InvestmentDetailResponse toDetailResponse(
      FixedDepositInvestment investment, InvestmentProjections proj) {
    return toDetailResponse(investment, proj, null, null);
  }

  public InvestmentDetailResponse toDetailResponse(
      FixedDepositInvestment investment,
      InvestmentProjections proj,
      MoneyMarketDealDetailResponse detail) {
    return toDetailResponse(investment, proj, detail, null);
  }

  public InvestmentDetailResponse toDetailResponse(
      FixedDepositInvestment investment,
      InvestmentProjections proj,
      MoneyMarketDealDetailResponse detail,
      BigDecimal accruedInterest) {
    BigDecimal principalAmount = detail != null ? detail.getPrincipalAmount() : null;
    LocalDate maturityDate =
        detail != null ? DateUtil.parseCbaDate(detail.getMaturityDate()) : null;
    return InvestmentDetailResponse.builder()
        .id(investment.getId())
        .dealId(investment.getDealId())
        .planName(investment.getPlanName())
        .emoji(investment.getEmoji())
        .color(investment.getColor())
        .productName(formatProductName(investment.getProductConfig().getProductName()))
        .productType(investment.getProductType())
        .principalAmount(principalAmount)
        .interestRate(detail != null ? detail.getInterestRate() : null)
        .taxRate(null)
        .tenureDays(detail != null ? detail.getTenor() : null)
        .startDate(detail != null ? DateUtil.parseCbaDate(detail.getEffectiveDate()) : null)
        .maturityDate(maturityDate)
        .grossInterest(proj != null ? proj.getGrossInterest() : null)
        .taxDeducted(proj != null ? proj.getTaxDeducted() : null)
        .netInterest(proj != null ? proj.getNetInterest() : null)
        .interestAtMaturity(investment.isInterestAtMaturity())
        .upfrontInterestPaid(investment.getUpfrontInterestPaid())
        .accruedInterest(accruedInterest)
        .maturityAmount(
            principalAmount != null && proj != null && proj.getNetInterest() != null
                ? principalAmount.add(proj.getNetInterest())
                : null)
        .settlementAccount(
            detail != null && detail.getSettlementAccount() != null
                ? detail.getSettlementAccount()
                : investment.getSettlementAccount())
        .status(investment.getStatus())
        .paymentFrequency(investment.getPaymentFrequency())
        .paymentSchedule(null)
        .createdAt(investment.getCreatedAt())
        .lastSyncedAt(investment.getLastSyncedAt())
        .liquidationDate(investment.getLiquidationDate())
        .liquidationPayout(investment.getLiquidationPayout())
        .liquidationPenalAmount(investment.getLiquidationPenalAmount())
        .liquidationWhtAmount(investment.getLiquidationWhtAmount())
        .build();
  }

  public InvestmentDashboardResponse toDashboardResponse(
      long totalInvestments,
      long activeInvestments,
      BigDecimal totalPrincipal,
      BigDecimal totalAccruedInterest,
      BigDecimal totalUpfrontInterestPaid,
      InvestmentDashboardResponse.PagedList activeDeals,
      InvestmentDashboardResponse.PagedList liquidatedDeals) {
    return InvestmentDashboardResponse.builder()
        .totalInvestments(totalInvestments)
        .activeInvestments(activeInvestments)
        .totalPrincipal(totalPrincipal)
        .totalAccruedInterest(totalAccruedInterest)
        .totalUpfrontInterestPaid(totalUpfrontInterestPaid)
        .activeDeals(activeDeals)
        .liquidatedDeals(liquidatedDeals)
        .build();
  }

  public InvestmentDashboardResponse.PagedList toPagedList(
      List<InvestmentSummaryResponse> all, int page, int size) {
    int totalRecords = all.size();
    int totalPages = size > 0 ? (int) Math.ceil((double) totalRecords / size) : 0;
    int fromIndex = page * size;
    int toIndex = Math.min(fromIndex + size, totalRecords);
    List<InvestmentSummaryResponse> items =
        fromIndex < totalRecords ? all.subList(fromIndex, toIndex) : List.of();
    return InvestmentDashboardResponse.PagedList.builder()
        .items(items)
        .page(page)
        .size(size)
        .totalPages(totalPages)
        .totalRecords(totalRecords)
        .build();
  }

  public InterestBreakdownResponse toBreakdownResponse(
      String investmentId, List<FixedDepositInterestAccrual> accruals) {
    List<InterestBreakdownResponse.AccrualEntry> entries =
        accruals.stream()
            .map(
                a ->
                    InterestBreakdownResponse.AccrualEntry.builder()
                        .date(a.getAccrualDate())
                        .dailyInterest(a.getDailyInterest())
                        .taxDeducted(a.getTaxDeducted())
                        .netDailyInterest(a.getNetDailyInterest())
                        .runningTotal(a.getRunningTotal())
                        .build())
            .collect(Collectors.toList());
    BigDecimal total = accruals.isEmpty() ? BigDecimal.ZERO : accruals.getLast().getRunningTotal();
    return InterestBreakdownResponse.builder()
        .investmentId(investmentId)
        .entries(entries)
        .totalNetInterest(total)
        .build();
  }

  public InterestBreakdownResponse.AccrualEntry toAccrualEntry(
      FixedDepositInterestAccrual accrual) {
    return InterestBreakdownResponse.AccrualEntry.builder()
        .date(accrual.getAccrualDate())
        .dailyInterest(accrual.getDailyInterest())
        .taxDeducted(accrual.getTaxDeducted())
        .netDailyInterest(accrual.getNetDailyInterest())
        .runningTotal(accrual.getRunningTotal())
        .build();
  }

  public InvestmentChartResponse toChartResponse(
      String investmentId, String month, List<InvestmentChartResponse.ChartPoint> points) {
    return InvestmentChartResponse.builder()
        .investmentId(investmentId)
        .month(month)
        .points(points)
        .build();
  }
}

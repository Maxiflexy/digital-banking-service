package com.fundquest.digitalbanking.investment.controller;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.investment.activity.ActivityResponse;
import com.fundquest.digitalbanking.investment.activity.ActivityService;
import com.fundquest.digitalbanking.investment.dto.request.FullLiquidationPreviewRequest;
import com.fundquest.digitalbanking.investment.dto.request.FullLiquidationSubmitRequest;
import com.fundquest.digitalbanking.investment.dto.request.InvestmentPreviewRequest;
import com.fundquest.digitalbanking.investment.dto.request.InvestmentSubmitRequest;
import com.fundquest.digitalbanking.investment.dto.request.PartialLiquidationPreviewRequest;
import com.fundquest.digitalbanking.investment.dto.request.PartialLiquidationSubmitRequest;
import com.fundquest.digitalbanking.investment.dto.request.TopUpPreviewRequest;
import com.fundquest.digitalbanking.investment.dto.request.TopUpSubmitRequest;
import com.fundquest.digitalbanking.investment.dto.request.UpdateInvestmentPlanRequest;
import com.fundquest.digitalbanking.investment.dto.response.FullLiquidationDetailResponse;
import com.fundquest.digitalbanking.investment.dto.response.FullLiquidationPreviewResponse;
import com.fundquest.digitalbanking.investment.dto.response.InterestBreakdownResponse;
import com.fundquest.digitalbanking.investment.dto.response.InvestmentChartResponse;
import com.fundquest.digitalbanking.investment.dto.response.InvestmentDashboardResponse;
import com.fundquest.digitalbanking.investment.dto.response.InvestmentDetailResponse;
import com.fundquest.digitalbanking.investment.dto.response.InvestmentPreviewResponse;
import com.fundquest.digitalbanking.investment.dto.response.MaxWithdrawalResponse;
import com.fundquest.digitalbanking.investment.dto.response.PartialLiquidationDetailResponse;
import com.fundquest.digitalbanking.investment.dto.response.PartialLiquidationPreviewResponse;
import com.fundquest.digitalbanking.investment.dto.response.PaymentFrequencyResponse;
import com.fundquest.digitalbanking.investment.dto.response.PortfolioBalanceResponse;
import com.fundquest.digitalbanking.investment.dto.response.PortfolioChartResponse;
import com.fundquest.digitalbanking.investment.dto.response.TenorOptionResponse;
import com.fundquest.digitalbanking.investment.dto.response.TopUpDetailResponse;
import com.fundquest.digitalbanking.investment.dto.response.TopUpPreviewResponse;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentProductType;
import com.fundquest.digitalbanking.investment.service.InvestmentService;
import com.fundquest.digitalbanking.investment.service.InvestmentStatementService;
import com.fundquest.digitalbanking.util.ClientHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(FIXED_DEPOSIT_BASE_PATH)
@Tag(name = TAG_INVESTMENT, description = TAG_INVESTMENT_DESCRIPTION)
public class InvestmentController {

  private final InvestmentService investmentService;
  private final ActivityService activityService;
  private final InvestmentStatementService investmentStatementService;

  @GetMapping(INVESTMENT_TENORS_ENDPOINT)
  @Operation(summary = OP_INVESTMENT_TENORS_SUMMARY, description = OP_INVESTMENT_TENORS_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<List<TenorOptionResponse>>> tenors(
      @RequestParam InvestmentProductType productType) {
    List<TenorOptionResponse> response = investmentService.getTenors(productType);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_TENORS, MSG_INVESTMENT_TENORS_DESC, response, true));
  }

  @GetMapping(INVESTMENT_PAYMENT_FREQUENCIES_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_PAYMENT_FREQUENCIES_SUMMARY,
      description = OP_INVESTMENT_PAYMENT_FREQUENCIES_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<List<PaymentFrequencyResponse>>> paymentFrequencies() {
    List<PaymentFrequencyResponse> response = investmentService.getPaymentFrequencies();
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_PAYMENT_FREQUENCIES,
            MSG_INVESTMENT_PAYMENT_FREQUENCIES,
            response,
            true));
  }

  @PostMapping(INVESTMENT_PREVIEW_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_PREVIEW_SUMMARY,
      description = OP_INVESTMENT_PREVIEW_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<InvestmentPreviewResponse>> preview(
      @Valid @RequestBody InvestmentPreviewRequest request) {
    InvestmentPreviewResponse response = investmentService.preview(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_PREVIEW, MSG_INVESTMENT_PREVIEW_DESC, response, true));
  }

  @PostMapping(INVESTMENT_SUBMIT_ENDPOINT)
  @Operation(summary = OP_INVESTMENT_SUBMIT_SUMMARY, description = OP_INVESTMENT_SUBMIT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<InvestmentDetailResponse>> submit(
      @Valid @RequestBody InvestmentSubmitRequest request) {
    InvestmentDetailResponse response = investmentService.submit(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_SUBMITTED, MSG_INVESTMENT_SUBMITTED_DESC, response, true));
  }

  @GetMapping(INVESTMENT_DASHBOARD_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_DASHBOARD_SUMMARY,
      description = OP_INVESTMENT_DASHBOARD_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<InvestmentDashboardResponse>> dashboard(
      @RequestParam InvestmentProductType productType,
      @RequestParam(defaultValue = "0") int activePage,
      @RequestParam(defaultValue = "0") int liquidatedPage,
      @RequestParam(defaultValue = "10") int size) {
    InvestmentDashboardResponse response =
        investmentService.getDashboard(productType, activePage, liquidatedPage, size);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_DASHBOARD, MSG_INVESTMENT_DASHBOARD, response, true));
  }

  @GetMapping(INVESTMENT_PORTFOLIO_CHART_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_PORTFOLIO_CHART_SUMMARY,
      description = OP_INVESTMENT_PORTFOLIO_CHART_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<PortfolioChartResponse>> portfolioChart(
      @RequestParam InvestmentProductType productType,
      @RequestParam int month,
      @RequestParam int year) {
    PortfolioChartResponse response = investmentService.getPortfolioChart(productType, month, year);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_PORTFOLIO_CHART, MSG_INVESTMENT_PORTFOLIO_CHART, response, true));
  }

  @GetMapping(INVESTMENT_PORTFOLIO_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_PORTFOLIO_SUMMARY,
      description = OP_INVESTMENT_PORTFOLIO_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<PortfolioBalanceResponse>> portfolio() {
    PortfolioBalanceResponse response = investmentService.getPortfolioBalance();
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_PORTFOLIO, MSG_INVESTMENT_PORTFOLIO, response, true));
  }

  @PostMapping(INVESTMENT_TOP_UP_PREVIEW_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_TOP_UP_PREVIEW_SUMMARY,
      description = OP_INVESTMENT_TOP_UP_PREVIEW_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<TopUpPreviewResponse>> topUpPreview(
      @Valid @RequestBody TopUpPreviewRequest request) {
    TopUpPreviewResponse response = investmentService.previewTopUp(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_TOP_UP_PREVIEW, MSG_INVESTMENT_TOP_UP_PREVIEW_DESC, response, true));
  }

  @PostMapping(INVESTMENT_TOP_UP_SUBMIT_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_TOP_UP_SUBMIT_SUMMARY,
      description = OP_INVESTMENT_TOP_UP_SUBMIT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<TopUpDetailResponse>> topUpSubmit(
      @Valid @RequestBody TopUpSubmitRequest request) {
    TopUpDetailResponse response = investmentService.submitTopUp(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_TOP_UP_SUBMITTED, MSG_INVESTMENT_TOP_UP_SUBMITTED_DESC, response, true));
  }

  @GetMapping(INVESTMENT_DETAIL_ENDPOINT)
  @Operation(summary = OP_INVESTMENT_DETAIL_SUMMARY, description = OP_INVESTMENT_DETAIL_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<InvestmentDetailResponse>> detail(@PathVariable String id) {
    InvestmentDetailResponse response = investmentService.getDetail(id);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_INVESTMENT_DETAIL, MSG_INVESTMENT_DETAIL, response, true));
  }

  @GetMapping(INVESTMENT_BREAKDOWN_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_BREAKDOWN_SUMMARY,
      description = OP_INVESTMENT_BREAKDOWN_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Page<InterestBreakdownResponse.AccrualEntry>>>
      interestBreakdown(@PathVariable String id, @RequestParam(defaultValue = "0") int page) {
    Page<InterestBreakdownResponse.AccrualEntry> response =
        investmentService.getInterestBreakdown(id, page);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_BREAKDOWN, MSG_INVESTMENT_BREAKDOWN, response, true));
  }

  @GetMapping(INVESTMENT_ACTIVITIES_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_ACTIVITIES_SUMMARY,
      description = OP_INVESTMENT_ACTIVITIES_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ActivityResponse>> activities(
      @PathVariable String id,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    ActivityResponse response = activityService.getActivities(id, page, size);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_ACTIVITIES, MSG_INVESTMENT_ACTIVITIES, response, true));
  }

  @GetMapping(INVESTMENT_STATEMENT_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_STATEMENT_SUMMARY,
      description = OP_INVESTMENT_STATEMENT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> requestStatement(
      @PathVariable String id, @RequestParam String startDate, @RequestParam String endDate) {
    investmentStatementService.sendStatementByEmail(id, startDate, endDate);
    return ResponseEntity.ok(new ApiResponseJson<>(null, MSG_INVESTMENT_STATEMENT));
  }

  @GetMapping(INVESTMENT_CHART_ENDPOINT)
  @Operation(summary = OP_INVESTMENT_CHART_SUMMARY, description = OP_INVESTMENT_CHART_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<InvestmentChartResponse>> chart(
      @PathVariable String id, @RequestParam int month, @RequestParam int year) {
    InvestmentChartResponse response = investmentService.getChart(id, month, year);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_INVESTMENT_CHART, MSG_INVESTMENT_CHART, response, true));
  }

  @PatchMapping(INVESTMENT_RENAME_ENDPOINT)
  @Operation(summary = OP_INVESTMENT_RENAME_SUMMARY, description = OP_INVESTMENT_RENAME_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<InvestmentDetailResponse>> updatePlan(
      @PathVariable String id, @Valid @RequestBody UpdateInvestmentPlanRequest request) {
    InvestmentDetailResponse response = investmentService.updatePlan(id, request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_INVESTMENT_RENAMED, MSG_INVESTMENT_RENAMED, response, true));
  }

  @GetMapping(INVESTMENT_MAX_WITHDRAWAL_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_MAX_WITHDRAWAL_SUMMARY,
      description = OP_INVESTMENT_MAX_WITHDRAWAL_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<MaxWithdrawalResponse>> getMaxWithdrawal(
      @PathVariable String id) {
    MaxWithdrawalResponse response = investmentService.getMaxWithdrawal(id);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_MAX_WITHDRAWAL, MSG_INVESTMENT_MAX_WITHDRAWAL, response, true));
  }

  @PostMapping(INVESTMENT_PARTIAL_LIQUIDATION_PREVIEW_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_PARTIAL_LIQUIDATION_PREVIEW_SUMMARY,
      description = OP_INVESTMENT_PARTIAL_LIQUIDATION_PREVIEW_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<PartialLiquidationPreviewResponse>>
      partialLiquidationPreview(@Valid @RequestBody PartialLiquidationPreviewRequest request) {
    PartialLiquidationPreviewResponse response =
        investmentService.previewPartialLiquidation(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_PARTIAL_LIQUIDATION_PREVIEW,
            MSG_INVESTMENT_PARTIAL_LIQUIDATION_PREVIEW_DESC,
            response,
            true));
  }

  @PostMapping(INVESTMENT_PARTIAL_LIQUIDATION_SUBMIT_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_PARTIAL_LIQUIDATION_SUBMIT_SUMMARY,
      description = OP_INVESTMENT_PARTIAL_LIQUIDATION_SUBMIT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<PartialLiquidationDetailResponse>> partialLiquidationSubmit(
      @Valid @RequestBody PartialLiquidationSubmitRequest request) {
    PartialLiquidationDetailResponse response = investmentService.submitPartialLiquidation(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_PARTIAL_LIQUIDATION_SUBMITTED,
            MSG_INVESTMENT_PARTIAL_LIQUIDATION_SUBMITTED_DESC,
            response,
            true));
  }

  @PostMapping(INVESTMENT_FULL_LIQUIDATION_PREVIEW_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_FULL_LIQUIDATION_PREVIEW_SUMMARY,
      description = OP_INVESTMENT_FULL_LIQUIDATION_PREVIEW_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<FullLiquidationPreviewResponse>> fullLiquidationPreview(
      @Valid @RequestBody FullLiquidationPreviewRequest request) {
    FullLiquidationPreviewResponse response = investmentService.previewFullLiquidation(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_FULL_LIQUIDATION_PREVIEW,
            MSG_INVESTMENT_FULL_LIQUIDATION_PREVIEW_DESC,
            response,
            true));
  }

  @PostMapping(INVESTMENT_FULL_LIQUIDATION_SUBMIT_ENDPOINT)
  @Operation(
      summary = OP_INVESTMENT_FULL_LIQUIDATION_SUBMIT_SUMMARY,
      description = OP_INVESTMENT_FULL_LIQUIDATION_SUBMIT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<FullLiquidationDetailResponse>> fullLiquidationSubmit(
      @Valid @RequestBody FullLiquidationSubmitRequest request) {
    FullLiquidationDetailResponse response = investmentService.submitFullLiquidation(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_INVESTMENT_FULL_LIQUIDATION_SUBMITTED,
            MSG_INVESTMENT_FULL_LIQUIDATION_SUBMITTED_DESC,
            response,
            true));
  }
}

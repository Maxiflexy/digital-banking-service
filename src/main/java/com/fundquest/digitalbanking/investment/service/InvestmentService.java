package com.fundquest.digitalbanking.investment.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.gateway.CbaInvestmentGateway;
import com.fundquest.digitalbanking.gateway.dto.CreateMoneyMarketDealRequest;
import com.fundquest.digitalbanking.gateway.dto.CustomerInvestmentsResponse;
import com.fundquest.digitalbanking.gateway.dto.DailyAccrualsResponse;
import com.fundquest.digitalbanking.gateway.dto.FullLiquidationSimulationResponse;
import com.fundquest.digitalbanking.gateway.dto.MoneyMarketDealDetailResponse;
import com.fundquest.digitalbanking.gateway.dto.MoneyMarketDealResponse;
import com.fundquest.digitalbanking.gateway.dto.PartialWithdrawalResponse;
import com.fundquest.digitalbanking.gateway.dto.SimulateMoneyMarketDealRequest;
import com.fundquest.digitalbanking.gateway.dto.SimulateMoneyMarketDealResponse;
import com.fundquest.digitalbanking.gateway.dto.SimulateTopUpRequest;
import com.fundquest.digitalbanking.gateway.dto.SimulateTopUpResponse;
import com.fundquest.digitalbanking.investment.dto.InvestmentProjections;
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
import com.fundquest.digitalbanking.investment.dto.response.InvestmentSummaryResponse;
import com.fundquest.digitalbanking.investment.dto.response.LiquidationRequestInfo;
import com.fundquest.digitalbanking.investment.dto.response.MaxWithdrawalResponse;
import com.fundquest.digitalbanking.investment.dto.response.PartialLiquidationDetailResponse;
import com.fundquest.digitalbanking.investment.dto.response.PartialLiquidationPreviewResponse;
import com.fundquest.digitalbanking.investment.dto.response.PaymentFrequencyResponse;
import com.fundquest.digitalbanking.investment.dto.response.PortfolioBalanceResponse;
import com.fundquest.digitalbanking.investment.dto.response.PortfolioChartResponse;
import com.fundquest.digitalbanking.investment.dto.response.TenorOptionResponse;
import com.fundquest.digitalbanking.investment.dto.response.TopUpDetailResponse;
import com.fundquest.digitalbanking.investment.dto.response.TopUpPreviewResponse;
import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.entity.FixedDepositProductConfig;
import com.fundquest.digitalbanking.investment.entity.InvestmentLiquidationRequest;
import com.fundquest.digitalbanking.investment.entity.InvestmentTopUp;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentProductType;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import com.fundquest.digitalbanking.investment.enumeration.LiquidationRequestStatus;
import com.fundquest.digitalbanking.investment.enumeration.LiquidationType;
import com.fundquest.digitalbanking.investment.enumeration.PaymentFrequency;
import com.fundquest.digitalbanking.investment.mapper.InvestmentMapper;
import com.fundquest.digitalbanking.investment.repository.FixedDepositInvestmentRepository;
import com.fundquest.digitalbanking.investment.repository.FixedDepositProductConfigRepository;
import com.fundquest.digitalbanking.investment.repository.InvestmentTopUpRepository;
import com.fundquest.digitalbanking.onboarding.service.PinValidationService;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.repository.projection.InvestmentUserProjection;
import com.fundquest.digitalbanking.util.DateUtil;
import com.fundquest.digitalbanking.util.RedisCacheUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvestmentService {

  private static final int PAGE_SIZE = 10;

  @Value("${investment.cba-effective-date-override:}")
  private String cbaEffectiveDateOverride;

  private final FixedDepositProductConfigRepository productConfigRepository;
  private final FixedDepositInvestmentRepository investmentRepository;
  private final InvestmentTopUpRepository topUpRepository;
  private final UserRepository userRepository;
  private final InvestmentAccountResolver accountResolver;
  private final CbaInvestmentGateway cbaInvestmentGateway;
  private final InvestmentCalculator calculator;
  private final InvestmentTokenService tokenService;
  private final InvestmentMapper investmentMapper;
  private final PinValidationService pinValidationService;
  private final InvestmentSyncService investmentSyncService;
  private final GoalvestService goalvestService;
  private final LiquidationRequestService liquidationRequestService;
  private final RedisCacheUtil cacheUtil;

  public List<PaymentFrequencyResponse> getPaymentFrequencies() {
    return Arrays.stream(PaymentFrequency.values())
        .map(
            f ->
                PaymentFrequencyResponse.builder()
                    .value(f)
                    .label(f.getLabel())
                    .description(f.getDescription())
                    .build())
        .collect(Collectors.toList());
  }

  @Transactional(readOnly = true)
  public List<TenorOptionResponse> getTenors(InvestmentProductType productType) {
    return switch (productType) {
      case QUEST_SAVE ->
          productConfigRepository.findByIsActiveTrueOrderByMinTenorDaysAscMinAmountAsc().stream()
              .filter(
                  c ->
                      !PRODUCT_NAME_QUEST_VAULT.equals(c.getProductName())
                          && !PRODUCT_NAME_INSTANT_VALUE_NOTE.equals(c.getProductName())
                          && !PRODUCT_NAME_SECURED_INCOME.equals(c.getProductName())
                          && !PRODUCT_NAME_STABLE_INCOME.equals(c.getProductName())
                          && !PRODUCT_NAME_GOAL_VEST.equals(c.getProductName()))
              .collect(
                  Collectors.toMap(
                      FixedDepositProductConfig::getMinTenorDays,
                      c -> c,
                      (existing, replacement) -> existing,
                      java.util.LinkedHashMap::new))
              .values()
              .stream()
              .map(investmentMapper::toTenorOption)
              .collect(Collectors.toList());
      case QUEST_LOCK ->
          productConfigRepository.findByIsActiveTrueOrderByMinTenorDaysAscMinAmountAsc().stream()
              .filter(c -> PRODUCT_NAME_QUEST_VAULT.equals(c.getProductName()))
              .collect(
                  Collectors.toMap(
                      FixedDepositProductConfig::getMinTenorDays,
                      c -> c,
                      (existing, replacement) -> existing,
                      java.util.LinkedHashMap::new))
              .values()
              .stream()
              .map(investmentMapper::toTenorOption)
              .collect(Collectors.toList());
      case INSTANT_PAY ->
          productConfigRepository.findByIsActiveTrueOrderByMinTenorDaysAscMinAmountAsc().stream()
              .filter(c -> PRODUCT_NAME_INSTANT_VALUE_NOTE.equals(c.getProductName()))
              .collect(
                  Collectors.toMap(
                      FixedDepositProductConfig::getMinTenorDays,
                      c -> c,
                      (existing, replacement) -> existing,
                      java.util.LinkedHashMap::new))
              .values()
              .stream()
              .map(investmentMapper::toTenorOption)
              .collect(Collectors.toList());
      case GOAL_VEST ->
          productConfigRepository.findByIsActiveTrueOrderByMinTenorDaysAscMinAmountAsc().stream()
              .filter(c -> PRODUCT_NAME_GOAL_VEST.equals(c.getProductName()))
              .collect(
                  Collectors.toMap(
                      FixedDepositProductConfig::getMinTenorDays,
                      c -> c,
                      (existing, replacement) -> existing,
                      java.util.LinkedHashMap::new))
              .values()
              .stream()
              .map(investmentMapper::toTenorOption)
              .collect(Collectors.toList());
      case STABLE_FUND ->
          productConfigRepository.findByIsActiveTrueOrderByMinTenorDaysAscMinAmountAsc().stream()
              .filter(
                  c ->
                      PRODUCT_NAME_SECURED_INCOME.equals(c.getProductName())
                          || PRODUCT_NAME_STABLE_INCOME.equals(c.getProductName()))
              .collect(
                  Collectors.toMap(
                      FixedDepositProductConfig::getMinTenorDays,
                      c -> c,
                      (existing, replacement) -> existing,
                      java.util.LinkedHashMap::new))
              .values()
              .stream()
              .map(investmentMapper::toTenorOption)
              .collect(Collectors.toList());
    };
  }

  @Transactional(readOnly = true)
  public InvestmentPreviewResponse preview(InvestmentPreviewRequest request) {
    String userId = getCurrentUserId();
    String settlementAccount =
        accountResolver.requireTier3SettlementAccount(userId, request.getProductType());
    rejectIfGoalVestClosurePending(request.getProductType(), settlementAccount);
    InvestmentUserProjection user = loadUser(userId);
    FixedDepositProductConfig config =
        resolveProductConfig(request.getProductType(), request.getAmount(), request.getTenorDays());

    calculator.validateAmount(request.getAmount(), config);

    boolean isGoalVest = request.getProductType() == InvestmentProductType.GOAL_VEST;
    requireAutoRolloverUnlessGoalVest(request.getProductType(), request.getAutoRollover());
    GoalvestService.Schedule goalvestSchedule =
        isGoalVest
            ? goalvestService.resolveSchedule(
                request.getAmount(),
                request.getContributionAmount(),
                request.getTargetAmount(),
                request.getContributionFrequency(),
                request.getStartDate(),
                request.getTenorDays())
            : null;

    if (request.getProductType() == InvestmentProductType.INSTANT_PAY
        && request.getAmount().compareTo(new BigDecimal("1000000")) < 0) {
      throw new BadRequestException(
          "Minimum investment amount for Instant Pay is ₦1,000,000", INVALID_REQUEST);
    }

    if (request.getProductType() == InvestmentProductType.STABLE_FUND
        && request.getAmount().compareTo(new BigDecimal("500000")) < 0) {
      throw new BadRequestException(
          "Minimum investment amount for Stable Fund is ₦500,000", INVALID_REQUEST);
    }

    if (request.getProductType() == InvestmentProductType.STABLE_FUND
        && request.getPaymentFrequency() == null) {
      throw new BadRequestException(
          MSG_INVESTMENT_PAYMENT_FREQUENCY_REQUIRED, INVESTMENT_PAYMENT_FREQUENCY_REQUIRED);
    }

    String cpId = user.getCbaCustomerCode();
    if (cpId == null || cpId.isBlank()) {
      throw new BadRequestException(MSG_CBA_CUSTOMER_CREATION_FAILED, CBA_CUSTOMER_CREATION_FAILED);
    }

    boolean isInstantPay = request.getProductType() == InvestmentProductType.INSTANT_PAY;
    SimulateMoneyMarketDealRequest simulateRequest =
        SimulateMoneyMarketDealRequest.builder()
            .mmDealId(config.getMmDealId())
            .cpId(cpId)
            .principalAmount(request.getAmount())
            .tenor(request.getTenorDays())
            .interestRate(config.getInterestRate())
            .settlementAccount(settlementAccount)
            .terminateAcctNo(settlementAccount)
            .remark(request.getPlanName())
            .autoRollover(Boolean.TRUE.equals(request.getAutoRollover()))
            .build();
    SimulateMoneyMarketDealResponse simulation =
        isInstantPay
            ? cbaInvestmentGateway.simulateLiability(simulateRequest)
            : cbaInvestmentGateway.simulateDeal(simulateRequest);

    InvestmentProjections proj =
        new InvestmentProjections(
            simulation.getGrossInterestAmount(),
            simulation.getWithholdingTaxAmount(),
            simulation.getNetInterestAmount());

    boolean instantPayUpfront = isInstantPay && Boolean.TRUE.equals(request.getUpfrontPayment());
    BigDecimal upfrontInterestPaid = instantPayUpfront ? simulation.getNetInterestAmount() : null;
    Boolean interestAtMaturity =
        isInstantPay ? !Boolean.TRUE.equals(request.getUpfrontPayment()) : null;

    BigDecimal finalMaturityAmount =
        upfrontInterestPaid != null ? request.getAmount() : simulation.getMaturityAmount();
    LocalDate finalMaturityDate =
        simulation.getMaturityDate() != null
            ? DateUtil.parseCbaDate(simulation.getMaturityDate())
            : LocalDate.now().plusDays(request.getTenorDays());

    String token =
        tokenService.generate(
            userId,
            request.getAmount(),
            request.getTenorDays(),
            config.getId(),
            settlementAccount,
            request.getPlanName(),
            Boolean.TRUE.equals(request.getAutoRollover()),
            request.getProductType(),
            finalMaturityAmount,
            simulation.getGrossInterestAmount(),
            finalMaturityDate.toString(),
            isGoalVest ? goalvestSchedule.tokenBinding() : null);

    String effectiveDate =
        (cbaEffectiveDateOverride != null && !cbaEffectiveDateOverride.isBlank())
            ? cbaEffectiveDateOverride
            : simulation.getEffectiveDate();

    InvestmentPreviewResponse response =
        investmentMapper.toPreviewResponse(
            request,
            config,
            proj,
            settlementAccount,
            token,
            upfrontInterestPaid,
            interestAtMaturity,
            finalMaturityAmount,
            finalMaturityDate,
            effectiveDate,
            isInstantPay ? simulation.getDiscount() : null,
            isInstantPay ? simulation.getEffectiveYield() : null);

    if (!isGoalVest) {
      return response;
    }
    GoalvestService.Projection plan =
        goalvestService.project(
            request.getAmount(), goalvestSchedule, finalMaturityDate, config, proj);
    return response.toBuilder()
        .targetAmount(goalvestSchedule.targetAmount())
        .contributionAmount(goalvestSchedule.contributionAmount())
        .contributionFrequency(goalvestSchedule.frequency())
        .startDate(goalvestSchedule.startDate())
        .endDate(goalvestSchedule.endDate())
        .firstContributionDate(plan.firstContributionDate())
        .numberOfContributions(plan.numberOfContributions())
        .totalContributions(plan.totalContributions())
        .projectedGrossInterest(plan.grossInterest())
        .projectedTaxDeducted(plan.taxDeducted())
        .projectedNetInterest(plan.netInterest())
        .projectedMaturityAmount(plan.maturityAmount())
        .build();
  }

  private void requireAutoRolloverUnlessGoalVest(
      InvestmentProductType productType, Boolean autoRollover) {
    if (productType != InvestmentProductType.GOAL_VEST && autoRollover == null) {
      throw new BadRequestException("Auto rollover preference is required", INVALID_REQUEST);
    }
  }

  public InvestmentDetailResponse submit(InvestmentSubmitRequest request) {
    String userId = getCurrentUserId();
    String settlementAccount =
        accountResolver.requireTier3SettlementAccount(userId, request.getProductType());
    rejectIfGoalVestClosurePending(request.getProductType(), settlementAccount);
    pinValidationService.verifyAndConsume(request.getPinAuthToken(), userId);
    InvestmentUserProjection user = loadUser(userId);
    FixedDepositProductConfig config =
        resolveProductConfig(request.getProductType(), request.getAmount(), request.getTenorDays());

    calculator.validateAmount(request.getAmount(), config);

    boolean isGoalVest = request.getProductType() == InvestmentProductType.GOAL_VEST;
    requireAutoRolloverUnlessGoalVest(request.getProductType(), request.getAutoRollover());
    GoalvestService.Schedule goalvestSchedule =
        isGoalVest
            ? goalvestService.resolveSchedule(
                request.getAmount(),
                request.getContributionAmount(),
                request.getTargetAmount(),
                request.getContributionFrequency(),
                request.getStartDate(),
                request.getTenorDays())
            : null;

    tokenService.verify(
        request.getReferenceToken(),
        userId,
        request.getAmount(),
        request.getTenorDays(),
        config.getId(),
        settlementAccount,
        request.getPlanName(),
        Boolean.TRUE.equals(request.getAutoRollover()),
        request.getProductType(),
        request.getMaturityAmount(),
        request.getGrossInterestAmount(),
        request.getMaturityDate(),
        isGoalVest ? goalvestSchedule.tokenBinding() : null);

    if (request.getProductType() == InvestmentProductType.STABLE_FUND
        && request.getPaymentFrequency() == null) {
      throw new BadRequestException(
          MSG_INVESTMENT_PAYMENT_FREQUENCY_REQUIRED, INVESTMENT_PAYMENT_FREQUENCY_REQUIRED);
    }

    String cpId = user.getCbaCustomerCode();
    if (cpId == null || cpId.isBlank()) {
      throw new BadRequestException(MSG_CBA_CUSTOMER_CREATION_FAILED, CBA_CUSTOMER_CREATION_FAILED);
    }

    LocalDate today = LocalDate.now();
    boolean isInstantPay = request.getProductType() == InvestmentProductType.INSTANT_PAY;
    boolean interestPaidAtMaturity =
        !isInstantPay || !Boolean.TRUE.equals(request.getUpfrontPayment());

    boolean enableFrequency =
        request.getProductType() == InvestmentProductType.STABLE_FUND
            && request.getPaymentFrequency() != null;
    int frequencyValue = enableFrequency ? request.getPaymentFrequency().getIntervalMonths() : 0;

    String firstPaymentDate =
        enableFrequency
            ? DateUtil.parseCbaDate(request.getEffectiveDate())
                    .plusMonths(request.getPaymentFrequency().getIntervalMonths())
                + "T00:00:00"
            : null;

    BigDecimal taxCharge =
        isInstantPay && request.getWithholdingTaxAmount() != null
            ? request.getWithholdingTaxAmount()
            : BigDecimal.ZERO;
    BigDecimal charge = isInstantPay ? config.getWithholdingTaxRate() : BigDecimal.ZERO;
    BigDecimal discount =
        isInstantPay && request.getDiscount() != null ? request.getDiscount() : BigDecimal.ZERO;
    BigDecimal effectiveYield =
        isInstantPay && request.getEffectiveYield() != null
            ? request.getEffectiveYield()
            : BigDecimal.ZERO;

    MoneyMarketDealResponse cbaResponse =
        cbaInvestmentGateway.createDeal(
            CreateMoneyMarketDealRequest.builder()
                .cpId(cpId)
                .mmDealId(config.getMmDealId())
                .principalAmount(request.getAmount())
                .effectiveDate(request.getEffectiveDate())
                .tenor(request.getTenorDays())
                .interestRate(config.getInterestRate())
                .settlementAccount(settlementAccount)
                .terminateAcctNo(settlementAccount)
                .remark(request.getPlanName())
                .dealCreatedBy(user.getFirstName() + " " + user.getLastName())
                .autoRollover(Boolean.TRUE.equals(request.getAutoRollover()))
                .autoRolloverType(Boolean.TRUE.equals(request.getAutoRollover()) ? 2 : 0)
                .enableFrequency(enableFrequency)
                .frequencyValue(frequencyValue)
                .firstPaymentDate(firstPaymentDate)
                .maturityAmount(request.getMaturityAmount())
                .interestAmount(request.getGrossInterestAmount())
                .maturityDate(request.getMaturityDate())
                .taxCharge(taxCharge)
                .charge(charge)
                .discount(discount)
                .discountValue(BigDecimal.ZERO)
                .effectiveYield(effectiveYield)
                .allowRate(true)
                .allowTenor(true)
                .accountOfficerCode("0")
                .introducerCode("0")
                .build());

    MoneyMarketDealResponse.DealData cbaData = (cbaResponse != null) ? cbaResponse.getData() : null;

    String dealId = cbaData != null ? cbaData.getDealId() : null;
    String investmentId = cbaData != null ? cbaData.getInvestmentId() : null;
    String cbaTransactionReference = cbaData != null ? cbaData.getTransactionReference() : null;

    if (dealId == null || dealId.isBlank()) {
      log.error(
          "CBA returned no deal ID for userId={} status={} reference={}",
          userId,
          cbaResponse != null ? cbaResponse.getStatus() : null,
          cbaTransactionReference);
      throw new BadRequestException(MSG_INVESTMENT_CREATION_FAILED, INVESTMENT_CREATION_FAILED);
    }

    LocalDate maturityDate =
        cbaData != null && cbaData.getMaturityDate() != null
            ? DateUtil.parseCbaDate(cbaData.getMaturityDate())
            : today.plusDays(request.getTenorDays());

    InvestmentProjections proj =
        cbaData != null && cbaData.getGrossInterestAmount() != null
            ? new InvestmentProjections(
                cbaData.getGrossInterestAmount(),
                cbaData.getWithholdingTaxAmount(),
                cbaData.getNetInterestAmount())
            : calculator.compute(request.getAmount(), request.getTenorDays(), config);

    FixedDepositInvestment investment = new FixedDepositInvestment();
    investment.setUserId(userId);
    investment.setProductConfig(config);
    investment.setCpId(cpId);
    investment.setDealId(dealId);
    investment.setInvestmentId(investmentId);
    investment.setCbaTransactionReference(cbaTransactionReference);
    investment.setPlanName(request.getPlanName());
    investment.setSettlementAccount(settlementAccount);
    investment.setAutoRollover(Boolean.TRUE.equals(request.getAutoRollover()));
    investment.setProductType(request.getProductType());
    investment.setInterestAtMaturity(
        request.getProductType() == InvestmentProductType.INSTANT_PAY
            && !Boolean.TRUE.equals(request.getUpfrontPayment()));
    investment.setPaymentFrequency(request.getPaymentFrequency());
    investment.setStatus(InvestmentStatus.ACTIVE);
    investment.setMaturityDate(maturityDate);
    investment.setPrincipalAmount(
        cbaData != null && cbaData.getPrincipalAmount() != null
            ? cbaData.getPrincipalAmount()
            : request.getAmount());
    investment.setInterestRate(
        cbaData != null && cbaData.getInterestRate() != null
            ? cbaData.getInterestRate()
            : config.getInterestRate());
    investment.setInitialPrincipalAmount(investment.getPrincipalAmount());
    investment.setStartDate(
        cbaData != null && cbaData.getEffectiveDate() != null
            ? DateUtil.parseCbaDate(cbaData.getEffectiveDate())
            : LocalDate.now(ZoneId.of("Africa/Lagos")));

    // For INSTANT_PAY upfront, record the credited interest paid upfront.
    if (investment.getProductType() == InvestmentProductType.INSTANT_PAY
        && !investment.isInterestAtMaturity()) {
      BigDecimal upfront = proj.getNetInterest();
      investment.setUpfrontInterestPaid(upfront);
    }

    investment = investmentRepository.save(investment);

    InvestmentDetailResponse detailResponse = investmentMapper.toDetailResponse(investment, proj);
    if (!isGoalVest) {
      return detailResponse;
    }
    try {
      goalvestService.createPlan(investment, goalvestSchedule, maturityDate);
    } catch (Exception e) {
      // The deal already exists in the CBA, so do not fail the request; ops can recreate the plan.
      log.error(
          "GoalVest deal {} created but contribution plan could not be saved for investment {}",
          dealId,
          investment.getId(),
          e);
    }
    return detailResponse.toBuilder()
        .goalvestPlan(goalvestService.getPlanInfo(investment.getId(), request.getAmount()))
        .build();
  }

  @Transactional(readOnly = true)
  public TopUpPreviewResponse previewTopUp(TopUpPreviewRequest request) {
    String userId = getCurrentUserId();
    accountResolver.requireTier3(userId);
    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(request.getInvestmentId(), userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));
    rejectIfGoalVestTopUpDuringClosure(userId, investment);

    MoneyMarketDealDetailResponse detail = requireDealDetail(investment);

    SimulateTopUpResponse simulation =
        cbaInvestmentGateway.simulateTopUp(
            SimulateTopUpRequest.builder()
                .dealId(investment.getDealId())
                .topUpAmount(request.getTopUpAmount())
                .build());

    if (simulation == null || simulation.getData() == null) {
      throw new BadRequestException(
          "Unable to simulate top-up — please try again later", RESOURCE_NOT_FOUND);
    }

    SimulateTopUpResponse.Data sim = simulation.getData();
    BigDecimal grossInterest =
        sim.getNewProjectedGrossInterest() != null
            ? sim.getNewProjectedGrossInterest()
            : BigDecimal.ZERO;
    BigDecimal netInterest =
        sim.getNewProjectedNetInterest() != null
            ? sim.getNewProjectedNetInterest()
            : BigDecimal.ZERO;
    BigDecimal taxDeducted = grossInterest.subtract(netInterest);
    BigDecimal newPrincipal =
        sim.getNewPrincipal() != null ? sim.getNewPrincipal() : BigDecimal.ZERO;
    BigDecimal totalMaturityAmount =
        sim.getNewMaturityAmount() != null
            ? sim.getNewMaturityAmount()
            : newPrincipal.add(netInterest);
    LocalDate effectiveMaturityDate = DateUtil.parseCbaDate(sim.getMaturityDate());

    BigDecimal currentBalance = sim.getCurrentPrincipal();
    LocalDate detailMaturityDate = DateUtil.parseCbaDate(detail.getMaturityDate());
    LocalDate detailEffectiveDate = DateUtil.parseCbaDate(detail.getEffectiveDate());
    Integer currentTenorDays =
        detailEffectiveDate != null
            ? (int) ChronoUnit.DAYS.between(detailEffectiveDate, LocalDate.now())
            : null;
    Integer remainingDays =
        detailMaturityDate != null
            ? (int) ChronoUnit.DAYS.between(LocalDate.now(), detailMaturityDate)
            : null;

    InvestmentProjections proj = new InvestmentProjections(grossInterest, taxDeducted, netInterest);
    String token =
        tokenService.generateTopUp(userId, request.getInvestmentId(), request.getTopUpAmount());

    return investmentMapper.toTopUpPreviewResponse(
        investment,
        investment.getProductConfig(),
        proj,
        currentBalance,
        request.getTopUpAmount(),
        newPrincipal,
        totalMaturityAmount,
        currentTenorDays,
        remainingDays,
        effectiveMaturityDate,
        token);
  }

  public TopUpDetailResponse submitTopUp(TopUpSubmitRequest request) {
    String userId = getCurrentUserId();
    accountResolver.requireTier3(userId);

    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(request.getInvestmentId(), userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));
    rejectIfGoalVestTopUpDuringClosure(userId, investment);
    pinValidationService.verifyAndConsume(request.getPinAuthToken(), userId);

    tokenService.verifyTopUp(
        request.getReferenceToken(), userId, request.getInvestmentId(), request.getTopUpAmount());

    InvestmentUserProjection user = loadUser(userId);
    String dealCreatedBy = user.getFirstName() + " " + user.getLastName();

    int additionalTenorDays = request.getTenorDays() != null ? request.getTenorDays() : 0;

    MoneyMarketDealResponse cbaResponse =
        cbaInvestmentGateway.topUpDeal(
            investmentMapper.toTopUpDealRequest(
                investment, request.getTopUpAmount(), additionalTenorDays, dealCreatedBy));

    BigDecimal newPrincipal =
        (cbaResponse != null && cbaResponse.getData() != null)
            ? cbaResponse.getData().getPrincipalAmount()
            : null;

    boolean cbaSuccess =
        cbaResponse != null && CBA_RESPONSE_STATUS_SUCCESS.equals(cbaResponse.getStatus());
    if (cbaSuccess) {
      if (newPrincipal != null) {
        investment.setPrincipalAmount(newPrincipal);
      } else if (investment.getPrincipalAmount() != null) {
        investment.setPrincipalAmount(
            investment.getPrincipalAmount().add(request.getTopUpAmount()));
      }
      if (cbaResponse.getData() != null && cbaResponse.getData().getInterestRate() != null) {
        investment.setInterestRate(cbaResponse.getData().getInterestRate());
      }
      if (additionalTenorDays > 0) {
        String cbaMaturity =
            cbaResponse.getData() != null ? cbaResponse.getData().getMaturityDate() : null;
        if (cbaMaturity != null) {
          investment.setMaturityDate(DateUtil.parseCbaDate(cbaMaturity));
        } else if (investment.getMaturityDate() != null) {
          investment.setMaturityDate(investment.getMaturityDate().plusDays(additionalTenorDays));
        }
      }
      investment = investmentRepository.save(investment);
    }

    recordTopUp(investment, request.getTopUpAmount(), newPrincipal, cbaResponse);

    return investmentMapper.toTopUpDetailResponse(investment, request, newPrincipal, null);
  }

  private void recordTopUp(
      FixedDepositInvestment investment,
      BigDecimal amount,
      BigDecimal principalAfter,
      MoneyMarketDealResponse cbaResponse) {
    if (cbaResponse == null || !CBA_RESPONSE_STATUS_SUCCESS.equals(cbaResponse.getStatus())) {
      return;
    }
    try {
      InvestmentTopUp topUp = new InvestmentTopUp();
      topUp.setInvestmentId(investment.getId());
      topUp.setUserId(investment.getUserId());
      topUp.setAmount(amount);
      topUp.setPrincipalAfter(principalAfter);
      topUp.setReference(
          cbaResponse.getData() != null ? cbaResponse.getData().getTransactionReference() : null);
      topUp.setTopUpDate(LocalDate.now(ZoneId.of("Africa/Lagos")));
      topUpRepository.save(topUp);
    } catch (Exception e) {
      log.error(
          "Top-up applied at the CBA but could not be recorded for investment {}",
          investment.getId(),
          e);
    }
  }

  @Transactional(readOnly = true)
  public MaxWithdrawalResponse getMaxWithdrawal(String id) {
    String userId = getCurrentUserId();
    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(id, userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    if (investment.getStatus() != InvestmentStatus.ACTIVE) {
      throw new BadRequestException(MSG_INVESTMENT_NOT_ACTIVE, INVESTMENT_NOT_ACTIVE);
    }

    MoneyMarketDealDetailResponse detail = requireDealDetail(investment);
    LocalDate detailMaturityDate = DateUtil.parseCbaDate(detail.getMaturityDate());
    BigDecimal currentPrincipal = detail.getPrincipalAmount();

    int remainingDays = (int) ChronoUnit.DAYS.between(LocalDate.now(), detailMaturityDate);
    if (remainingDays <= 0) {
      throw new BadRequestException(MSG_INVESTMENT_ALREADY_MATURED, INVESTMENT_ALREADY_MATURED);
    }

    FixedDepositProductConfig config = investment.getProductConfig();
    BigDecimal minimumRequiredBalance = config.getMinAmount();

    BigDecimal maxWithdrawable =
        currentPrincipal.subtract(minimumRequiredBalance).max(BigDecimal.ZERO);

    return MaxWithdrawalResponse.builder()
        .investmentId(investment.getId())
        .planName(investment.getPlanName())
        .productName(config.getProductName())
        .currentPrincipal(currentPrincipal)
        .minimumRequiredBalance(minimumRequiredBalance)
        .maximumWithdrawableAmount(maxWithdrawable)
        .build();
  }

  public PartialLiquidationPreviewResponse previewPartialLiquidation(
      PartialLiquidationPreviewRequest request) {
    String userId = getCurrentUserId();
    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(request.getInvestmentId(), userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    if (investment.getStatus() != InvestmentStatus.ACTIVE) {
      throw new BadRequestException(MSG_INVESTMENT_NOT_ACTIVE, INVESTMENT_NOT_ACTIVE);
    }

    if (investment.getProductType() == InvestmentProductType.QUEST_LOCK) {
      throw new BadRequestException(
          "Partial liquidation is not available for QUEST_LOCK investments. Please use full liquidation.",
          INVALID_REQUEST);
    }

    if (investment.getDealId() == null) {
      throw new BadRequestException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND);
    }

    liquidationRequestService.rejectIfPending(investment.getId());

    PartialWithdrawalResponse cbaData =
        cbaInvestmentGateway.validatePartialWithdrawal(
            investment.getDealId(), request.getLiquidationAmount());

    if (cbaData == null || !CBA_RESPONSE_STATUS_SUCCESS.equals(cbaData.getStatus())) {
      throw new BadRequestException(
          "Unable to validate partial withdrawal — please try again later", RESOURCE_NOT_FOUND);
    }

    String token =
        tokenService.generatePartialLiquidation(
            userId, request.getInvestmentId(), request.getLiquidationAmount());

    return investmentMapper.toPartialLiquidationPreviewResponse(
        investment, investment.getProductConfig(), request.getLiquidationAmount(), cbaData, token);
  }

  public PartialLiquidationDetailResponse submitPartialLiquidation(
      PartialLiquidationSubmitRequest request) {
    String userId = getCurrentUserId();

    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(request.getInvestmentId(), userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    if (investment.getStatus() != InvestmentStatus.ACTIVE) {
      throw new BadRequestException(MSG_INVESTMENT_NOT_ACTIVE, INVESTMENT_NOT_ACTIVE);
    }

    if (investment.getProductType() == InvestmentProductType.QUEST_LOCK) {
      throw new BadRequestException(
          "Partial liquidation is not available for QUEST_LOCK investments. Please use full liquidation.",
          INVALID_REQUEST);
    }

    if (investment.getDealId() == null) {
      throw new BadRequestException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND);
    }

    BigDecimal liquidationAmount = request.getLiquidationAmount();

    tokenService.verifyPartialLiquidation(
        request.getReferenceToken(), userId, request.getInvestmentId(), liquidationAmount);

    String cpId = investment.getCpId();
    if (cpId == null || cpId.isBlank()) {
      throw new BadRequestException(MSG_CBA_CUSTOMER_CREATION_FAILED, CBA_CUSTOMER_CREATION_FAILED);
    }

    InvestmentUserProjection user = loadUser(userId);
    String effectiveDate =
        OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MILLIS).toString();

    liquidationRequestService.rejectIfPending(investment.getId());
    pinValidationService.verifyAndConsume(request.getPinAuthToken(), userId);

    InvestmentLiquidationRequest liquidationRequest =
        liquidationRequestService.submit(
            investment,
            LiquidationType.PARTIAL,
            liquidationAmount,
            investment.getSettlementAccount(),
            effectiveDate,
            user.getFirstName() + " " + user.getLastName());

    return investmentMapper.toPartialLiquidationDetailResponse(investment, liquidationRequest);
  }

  @Transactional(readOnly = true)
  public FullLiquidationPreviewResponse previewFullLiquidation(
      FullLiquidationPreviewRequest request) {
    String userId = getCurrentUserId();
    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(request.getInvestmentId(), userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    if (investment.getStatus() != InvestmentStatus.ACTIVE) {
      throw new BadRequestException(MSG_INVESTMENT_NOT_ACTIVE, INVESTMENT_NOT_ACTIVE);
    }

    liquidationRequestService.rejectIfPending(investment.getId());

    FullLiquidationSimulationResponse cbaData =
        cbaInvestmentGateway.simulateFullLiquidation(investment.getDealId());

    String token = tokenService.generateFullLiquidation(userId, request.getInvestmentId());

    return investmentMapper.toFullLiquidationPreviewResponse(
        investment, investment.getProductConfig(), cbaData, token);
  }

  public FullLiquidationDetailResponse submitFullLiquidation(FullLiquidationSubmitRequest request) {
    String userId = getCurrentUserId();

    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(request.getInvestmentId(), userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    if (investment.getStatus() != InvestmentStatus.ACTIVE) {
      throw new BadRequestException(MSG_INVESTMENT_NOT_ACTIVE, INVESTMENT_NOT_ACTIVE);
    }

    tokenService.verifyFullLiquidation(
        request.getReferenceToken(), userId, request.getInvestmentId());

    String cpId = investment.getCpId();
    if (cpId == null || cpId.isBlank()) {
      throw new BadRequestException(MSG_CBA_CUSTOMER_CREATION_FAILED, CBA_CUSTOMER_CREATION_FAILED);
    }

    InvestmentUserProjection user = loadUser(userId);
    String settlementAccount = resolveSettlementAccount(user);

    String effectiveDate = LocalDate.now().toString();

    liquidationRequestService.rejectIfPending(investment.getId());
    pinValidationService.verifyAndConsume(request.getPinAuthToken(), userId);

    InvestmentLiquidationRequest liquidationRequest =
        liquidationRequestService.submit(
            investment,
            LiquidationType.FULL,
            null,
            settlementAccount,
            effectiveDate,
            user.getFirstName() + " " + user.getLastName());

    return investmentMapper.toFullLiquidationDetailResponse(investment, liquidationRequest);
  }

  @Transactional(readOnly = true)
  public InvestmentDashboardResponse getDashboard(
      InvestmentProductType productType, int activePage, int liquidatedPage, int size) {
    String userId = getCurrentUserId();
    InvestmentUserProjection user = loadUser(userId);

    String cpId = user.getCbaCustomerCode();
    if (cpId == null || cpId.isBlank()) {
      throw new BadRequestException(MSG_CBA_CUSTOMER_CREATION_FAILED, CBA_CUSTOMER_CREATION_FAILED);
    }

    // Fetch all deals from CBA; pagination is applied locally after productType filtering
    CustomerInvestmentsResponse cbaResponse =
        cbaInvestmentGateway.getCustomerInvestments(cpId, 0, 1000);

    List<FixedDepositInvestment> localInvestments =
        investmentRepository.findByUserIdAndProductTypeOrderByCreatedAtDesc(userId, productType);

    Map<String, FixedDepositInvestment> localByDealId =
        localInvestments.stream()
            .filter(i -> i.getDealId() != null)
            .collect(Collectors.toMap(FixedDepositInvestment::getDealId, i -> i, (a, b) -> a));

    BigDecimal totalUpfrontInterestPaid =
        localInvestments.stream()
            .map(
                i ->
                    i.getUpfrontInterestPaid() != null
                        ? i.getUpfrontInterestPaid()
                        : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    if (cbaResponse == null || cbaResponse.getData() == null) {
      InvestmentDashboardResponse.PagedList empty =
          InvestmentDashboardResponse.PagedList.builder()
              .items(List.of())
              .page(0)
              .size(size)
              .totalPages(0)
              .totalRecords(0)
              .build();
      return investmentMapper.toDashboardResponse(
          0, 0, BigDecimal.ZERO, BigDecimal.ZERO, totalUpfrontInterestPaid, empty, empty);
    }

    CustomerInvestmentsResponse.Data data = cbaResponse.getData();
    List<CustomerInvestmentsResponse.DealEntry> deals =
        data.getDeals() != null ? data.getDeals() : List.of();

    List<CustomerInvestmentsResponse.DealEntry> unmatched =
        deals.stream()
            .filter(d -> d.getDealId() != null && !localByDealId.containsKey(d.getDealId()))
            .collect(Collectors.toList());

    if (!unmatched.isEmpty()) {
      investmentSyncService.syncMissingCbaDeals(unmatched, userId, cpId, user).stream()
          .filter(inv -> productType == inv.getProductType())
          .forEach(inv -> localByDealId.put(inv.getDealId(), inv));
    }

    // Filter all CBA deals by productType using local join, then paginate in-memory
    List<InvestmentSummaryResponse> allMatchingSummaries =
        deals.stream()
            .filter(deal -> localByDealId.containsKey(deal.getDealId()))
            .filter(
                deal -> belongsToProduct(deal, localByDealId.get(deal.getDealId()), productType))
            .map(
                deal ->
                    investmentMapper.toSummaryResponse(deal, localByDealId.get(deal.getDealId())))
            .collect(Collectors.toList());

    if (productType == InvestmentProductType.GOAL_VEST) {
      allMatchingSummaries = goalvestService.enrichSummaries(allMatchingSummaries);
    }

    allMatchingSummaries = withLiquidationRequests(allMatchingSummaries);

    // Split by status — active and everything else (liquidated/matured/disapproved)
    List<InvestmentSummaryResponse> allActive =
        allMatchingSummaries.stream()
            .filter(s -> s.getStatus() == InvestmentStatus.ACTIVE)
            .collect(Collectors.toList());
    List<InvestmentSummaryResponse> allLiquidated =
        allMatchingSummaries.stream()
            .filter(s -> s.getStatus() != InvestmentStatus.ACTIVE)
            .collect(Collectors.toList());

    // Stats always come from ALL active deals regardless of pagination
    long totalCount = allMatchingSummaries.size();
    long activeCount = allActive.size();
    BigDecimal totalPrincipal =
        allActive.stream()
            .map(s -> s.getPrincipalAmount() != null ? s.getPrincipalAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    BigDecimal totalAccrued =
        allActive.stream()
            .map(
                s ->
                    s.getAccruedInterestTillDate() != null
                        ? s.getAccruedInterestTillDate()
                        : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    return investmentMapper.toDashboardResponse(
        totalCount,
        activeCount,
        totalPrincipal,
        totalAccrued,
        totalUpfrontInterestPaid,
        investmentMapper.toPagedList(allActive, activePage, size),
        investmentMapper.toPagedList(allLiquidated, liquidatedPage, size));
  }

  private List<InvestmentSummaryResponse> withLiquidationRequests(
      List<InvestmentSummaryResponse> summaries) {
    Map<String, LiquidationRequestInfo> latest =
        liquidationRequestService.getLatestByInvestment(
            summaries.stream().map(InvestmentSummaryResponse::getId).toList());
    return summaries.stream()
        .map(s -> s.toBuilder().liquidationRequest(latest.get(s.getId())).build())
        .collect(Collectors.toList());
  }

  /**
   * The deal detail only carries a numeric status id, so the status text is read from the CBA
   * customer-investments list, the same source and rule the dashboard uses. Falls back to the
   * stored status if the deal is not found or the CBA call fails.
   */
  private InvestmentStatus resolveStatusFromCba(FixedDepositInvestment investment) {
    if (investment.getDealId() == null || investment.getCpId() == null) {
      return investment.getStatus();
    }
    try {
      CustomerInvestmentsResponse response =
          cbaInvestmentGateway.getCustomerInvestments(investment.getCpId(), 0, 1000);
      if (response == null || response.getData() == null || response.getData().getDeals() == null) {
        return investment.getStatus();
      }
      return response.getData().getDeals().stream()
          .filter(deal -> investment.getDealId().equals(deal.getDealId()))
          .findFirst()
          .map(deal -> InvestmentMapper.resolveStatus(deal.getDealStatus(), investment))
          .orElse(investment.getStatus());
    } catch (Exception e) {
      log.warn(
          "CBA status lookup failed for dealId={}: {}", investment.getDealId(), e.getMessage());
      return investment.getStatus();
    }
  }

  /** GoalVest is recognised by the CBA's own product name; other products by our stored type. */
  private boolean belongsToProduct(
      CustomerInvestmentsResponse.DealEntry deal,
      FixedDepositInvestment local,
      InvestmentProductType productType) {
    if (productType == InvestmentProductType.GOAL_VEST) {
      return investmentSyncService.resolveProductType(deal.getProductName()) == productType;
    }
    return productType == local.getProductType();
  }

  private void rejectIfGoalVestTopUpDuringClosure(
      String userId, FixedDepositInvestment investment) {
    if (investment.getProductType() == InvestmentProductType.GOAL_VEST) {
      rejectIfGoalVestClosurePending(
          InvestmentProductType.GOAL_VEST,
          accountResolver.requireTier3SettlementAccount(userId, InvestmentProductType.GOAL_VEST));
    }
  }

  private void rejectIfGoalVestClosurePending(
      InvestmentProductType productType, String accountNumber) {
    if (productType == InvestmentProductType.GOAL_VEST
        && cacheUtil.hasKey(CLOSURE_PENDING_CACHE_PREFIX + accountNumber)) {
      throw new BadRequestException(
          MSG_GOALVEST_CLOSURE_BLOCKS_INVESTMENT, GOALVEST_CLOSURE_BLOCKS_INVESTMENT);
    }
  }

  public Integer countActiveGoalVestInvestments(String userId, String cbaCustomerCode) {
    CustomerInvestmentsResponse response =
        cbaInvestmentGateway.getCustomerInvestments(cbaCustomerCode, 0, 1000);
    if (response == null || response.getData() == null) {
      return investmentRepository.existsByUserIdAndProductType(
              userId, InvestmentProductType.GOAL_VEST)
          ? null
          : 0;
    }
    List<CustomerInvestmentsResponse.DealEntry> deals =
        response.getData().getDeals() != null ? response.getData().getDeals() : List.of();

    Map<String, FixedDepositInvestment> localByDealId =
        investmentRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
            .filter(i -> i.getDealId() != null)
            .collect(Collectors.toMap(FixedDepositInvestment::getDealId, i -> i, (a, b) -> a));

    long activeInCba =
        deals.stream()
            .filter(deal -> isActiveGoalVestDeal(deal, localByDealId.get(deal.getDealId())))
            .count();

    Set<String> cbaDealIds =
        deals.stream()
            .map(CustomerInvestmentsResponse.DealEntry::getDealId)
            .collect(Collectors.toSet());
    long activeOnlyLocally =
        investmentRepository
            .findByUserIdAndProductTypeOrderByCreatedAtDesc(userId, InvestmentProductType.GOAL_VEST)
            .stream()
            .filter(i -> i.getStatus() == InvestmentStatus.ACTIVE)
            .filter(i -> i.getDealId() == null || !cbaDealIds.contains(i.getDealId()))
            .count();

    return Math.toIntExact(activeInCba + activeOnlyLocally);
  }

  private boolean isActiveGoalVestDeal(
      CustomerInvestmentsResponse.DealEntry deal, FixedDepositInvestment local) {
    boolean goalVest =
        investmentSyncService.resolveProductType(deal.getProductName())
                == InvestmentProductType.GOAL_VEST
            || (local != null && local.getProductType() == InvestmentProductType.GOAL_VEST);
    if (!goalVest) {
      return false;
    }
    if (local != null) {
      return InvestmentMapper.resolveStatus(deal.getDealStatus(), local) == InvestmentStatus.ACTIVE;
    }
    String status = deal.getDealStatus() == null ? "" : deal.getDealStatus().toLowerCase();
    return !Set.of("matured", "liquidated", "disapproved").contains(status);
  }

  @Transactional(readOnly = true)
  public PortfolioBalanceResponse getPortfolioBalance() {
    String userId = getCurrentUserId();
    InvestmentUserProjection user = loadUser(userId);
    String cpId = user.getCbaCustomerCode();

    BigDecimal totalPrincipal = BigDecimal.ZERO;
    BigDecimal totalAccruedInterest = BigDecimal.ZERO;
    BigDecimal portfolioBalance = BigDecimal.ZERO;

    if (cpId != null && !cpId.isBlank()) {
      try {
        CustomerInvestmentsResponse cbaResponse =
            cbaInvestmentGateway.getCustomerInvestments(cpId, 0, 1000);
        if (cbaResponse != null
            && cbaResponse.getData() != null
            && cbaResponse.getData().getSummary() != null) {
          CustomerInvestmentsResponse.Summary summary = cbaResponse.getData().getSummary();
          totalPrincipal =
              summary.getTotalPrincipal() != null ? summary.getTotalPrincipal() : BigDecimal.ZERO;
          totalAccruedInterest =
              summary.getTotalInterestAmount() != null
                  ? summary.getTotalInterestAmount()
                  : BigDecimal.ZERO;
          portfolioBalance =
              summary.getTotalMaturityAmount() != null
                  ? summary.getTotalMaturityAmount()
                  : totalPrincipal.add(totalAccruedInterest);
        }
      } catch (Exception e) {
        log.warn("CBA portfolio fetch failed for cpId={}: {}", cpId, e.getMessage());
      }
    }

    List<InvestmentProductType> activeTypes =
        investmentRepository.findDistinctProductTypesByUserId(userId);
    return PortfolioBalanceResponse.builder()
        .totalPrincipal(totalPrincipal)
        .totalAccruedInterest(totalAccruedInterest)
        .portfolioBalance(portfolioBalance)
        .hasQuestSave(activeTypes.contains(InvestmentProductType.QUEST_SAVE))
        .hasQuestLock(activeTypes.contains(InvestmentProductType.QUEST_LOCK))
        .hasInstantPay(activeTypes.contains(InvestmentProductType.INSTANT_PAY))
        .hasStableFund(activeTypes.contains(InvestmentProductType.STABLE_FUND))
        .hasGoalVest(activeTypes.contains(InvestmentProductType.GOAL_VEST))
        .build();
  }

  @Transactional(readOnly = true)
  public PortfolioChartResponse getPortfolioChart(
      InvestmentProductType productType, int month, int year) {
    if (month < 1 || month > 12) {
      throw new BadRequestException("Month must be between 1 and 12", INVALID_REQUEST);
    }

    LocalDate from = LocalDate.of(year, month, 1);
    LocalDate to = from.withDayOfMonth(from.lengthOfMonth());
    String monthLabel = YearMonth.of(year, month).toString();

    List<PortfolioChartResponse.ChartPoint> points = buildEmptyDailyPoints(from, to);
    return PortfolioChartResponse.builder().month(monthLabel).points(points).build();
  }

  private List<PortfolioChartResponse.ChartPoint> buildEmptyDailyPoints(
      LocalDate from, LocalDate to) {
    List<PortfolioChartResponse.ChartPoint> points = new ArrayList<>();
    LocalDate current = from;
    while (!current.isAfter(to)) {
      points.add(
          PortfolioChartResponse.ChartPoint.builder().date(current).value(BigDecimal.ZERO).build());
      current = current.plusDays(1);
    }
    return points;
  }

  @Transactional(readOnly = true)
  public InvestmentDetailResponse getDetail(String id) {
    String userId = getCurrentUserId();
    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(id, userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    InvestmentProjections proj = null;
    MoneyMarketDealDetailResponse detail = null;
    BigDecimal accruedInterest = null;

    if (investment.getDealId() != null) {
      try {
        detail = cbaInvestmentGateway.getMoneyMarketDealDetail(investment.getDealId());
        if (detail != null
            && detail.getInterestAmount() != null
            && detail.getMaturityAmount() != null
            && detail.getPrincipalAmount() != null) {
          BigDecimal grossInterest = detail.getInterestAmount();
          BigDecimal netInterest = detail.getMaturityAmount().subtract(detail.getPrincipalAmount());
          BigDecimal taxDeducted = grossInterest.subtract(netInterest);
          proj = new InvestmentProjections(grossInterest, taxDeducted, netInterest);
        }
      } catch (Exception e) {
        log.warn(
            "CBA detail fetch failed for dealId={}: {}", investment.getDealId(), e.getMessage());
      }

      try {
        DailyAccrualsResponse accruals =
            cbaInvestmentGateway.getDailyAccruals(investment.getDealId(), 1, 1);
        if (accruals != null && accruals.getData() != null) {
          accruedInterest = accruals.getData().getRunningNetTotal();
        }
      } catch (Exception e) {
        log.warn(
            "CBA accruals fetch failed for dealId={}: {}", investment.getDealId(), e.getMessage());
      }
    }

    LiquidationRequestInfo liquidationRequest =
        liquidationRequestService.getLatest(investment.getId());
    InvestmentDetailResponse response =
        investmentMapper.toDetailResponse(investment, proj, detail, accruedInterest).toBuilder()
            .status(resolveStatusFromCba(investment))
            .liquidationRequest(liquidationRequest)
            .liquidationPending(
                liquidationRequest != null
                    && liquidationRequest.getStatus() == LiquidationRequestStatus.PENDING)
            .build();
    if (investment.getProductType() == InvestmentProductType.GOAL_VEST) {
      return response.toBuilder()
          .goalvestPlan(
              goalvestService.getPlanInfo(
                  investment.getId(), detail != null ? detail.getPrincipalAmount() : null))
          .build();
    }
    return response;
  }

  @Transactional(readOnly = true)
  public Page<InterestBreakdownResponse.AccrualEntry> getInterestBreakdown(String id, int page) {
    String userId = getCurrentUserId();
    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(id, userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    if (investment.getDealId() == null) {
      return Page.empty();
    }

    try {
      DailyAccrualsResponse accruals =
          cbaInvestmentGateway.getDailyAccruals(investment.getDealId(), page + 1, PAGE_SIZE);
      if (accruals == null || accruals.getData() == null) {
        return Page.empty();
      }
      DailyAccrualsResponse.Data data = accruals.getData();
      List<InterestBreakdownResponse.AccrualEntry> entries =
          data.getEntries() != null
              ? data.getEntries().stream()
                  .map(
                      e ->
                          InterestBreakdownResponse.AccrualEntry.builder()
                              .date(e.getDate() != null ? LocalDate.parse(e.getDate()) : null)
                              .dailyInterest(e.getDailyGrossInterest())
                              .taxDeducted(e.getWhtDeducted())
                              .netDailyInterest(e.getDailyNetInterest())
                              .runningTotal(e.getRunningNetTotal())
                              .build())
                  .toList()
              : List.of();
      int totalRecords = data.getTotalRecords() != null ? data.getTotalRecords() : entries.size();
      return new org.springframework.data.domain.PageImpl<>(
          entries, PageRequest.of(page, PAGE_SIZE), totalRecords);
    } catch (Exception e) {
      log.warn(
          "CBA accruals fetch failed for dealId={}: {}", investment.getDealId(), e.getMessage());
      return Page.empty();
    }
  }

  @Transactional(readOnly = true)
  public InvestmentChartResponse getChart(String id, int month, int year) {
    if (month < 1 || month > 12) {
      throw new BadRequestException("Month must be between 1 and 12", INVALID_REQUEST);
    }
    String userId = getCurrentUserId();
    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(id, userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    LocalDate from = LocalDate.of(year, month, 1);
    LocalDate to = from.withDayOfMonth(from.lengthOfMonth());
    String monthLabel = YearMonth.of(year, month).toString();

    if (investment.getDealId() == null) {
      return investmentMapper.toChartResponse(id, monthLabel, buildEmptyChartPoints(from, to));
    }

    try {
      DailyAccrualsResponse accruals =
          cbaInvestmentGateway.getDailyAccruals(investment.getDealId(), 1, 1000);
      if (accruals == null
          || accruals.getData() == null
          || accruals.getData().getEntries() == null) {
        return investmentMapper.toChartResponse(id, monthLabel, buildEmptyChartPoints(from, to));
      }

      Map<LocalDate, BigDecimal> dailyMap =
          accruals.getData().getEntries().stream()
              .filter(e -> e.getDate() != null)
              .collect(
                  Collectors.toMap(
                      e -> LocalDate.parse(e.getDate()),
                      DailyAccrualsResponse.AccrualEntry::getRunningNetTotal,
                      (a, b) -> b));

      List<InvestmentChartResponse.ChartPoint> points = new ArrayList<>();
      LocalDate current = from;
      while (!current.isAfter(to)) {
        points.add(
            InvestmentChartResponse.ChartPoint.builder()
                .date(current)
                .runningTotal(dailyMap.getOrDefault(current, BigDecimal.ZERO))
                .build());
        current = current.plusDays(1);
      }
      return investmentMapper.toChartResponse(id, monthLabel, points);
    } catch (Exception e) {
      log.warn("CBA chart fetch failed for dealId={}: {}", investment.getDealId(), e.getMessage());
      return investmentMapper.toChartResponse(id, monthLabel, buildEmptyChartPoints(from, to));
    }
  }

  private List<InvestmentChartResponse.ChartPoint> buildEmptyChartPoints(
      LocalDate from, LocalDate to) {
    List<InvestmentChartResponse.ChartPoint> points = new ArrayList<>();
    LocalDate current = from;
    while (!current.isAfter(to)) {
      points.add(
          InvestmentChartResponse.ChartPoint.builder()
              .date(current)
              .runningTotal(BigDecimal.ZERO)
              .build());
      current = current.plusDays(1);
    }
    return points;
  }

  @Transactional
  public InvestmentDetailResponse updatePlan(String id, UpdateInvestmentPlanRequest request) {
    String userId = getCurrentUserId();
    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(id, userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    if (request.getPlanName() != null) investment.setPlanName(request.getPlanName());
    if (request.getEmoji() != null) investment.setEmoji(request.getEmoji());
    if (request.getColor() != null) investment.setColor(request.getColor());
    investment = investmentRepository.save(investment);

    return investmentMapper.toDetailResponse(investment, null);
  }

  private InvestmentUserProjection loadUser(String userId) {
    return userRepository
        .findInvestmentUserById(userId)
        .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));
  }

  private FixedDepositProductConfig resolveProductConfig(
      InvestmentProductType productType, BigDecimal amount, int tenorDays) {
    if (amount.compareTo(new BigDecimal("500000000")) >= 0) {
      throw new BadRequestException(
          "For investments of ₦500,000,000 and above, please contact us directly.",
          INVESTMENT_PRODUCT_UNAVAILABLE);
    }
    return switch (productType) {
      case QUEST_SAVE -> {
        List<FixedDepositProductConfig> questSaveConfigs =
            productConfigRepository.findActiveConfigsForTenorAndAmount(
                tenorDays,
                amount,
                List.of(
                    PRODUCT_NAME_QUEST_VAULT,
                    PRODUCT_NAME_INSTANT_VALUE_NOTE,
                    PRODUCT_NAME_SECURED_INCOME,
                    PRODUCT_NAME_STABLE_INCOME,
                    PRODUCT_NAME_GOAL_VEST));
        if (questSaveConfigs.isEmpty()) {
          throw new BadRequestException(
              String.format(MSG_QUEST_SAVE_PRODUCT_UNAVAILABLE, tenorDays),
              INVESTMENT_PRODUCT_UNAVAILABLE);
        }
        yield questSaveConfigs.get(0);
      }
      case QUEST_LOCK ->
          productConfigRepository
              .findActiveConfigByProductNameForTenorAndAmount(
                  PRODUCT_NAME_QUEST_VAULT, tenorDays, amount)
              .orElseThrow(
                  () ->
                      new BadRequestException(
                          String.format(MSG_QUEST_LOCK_PRODUCT_UNAVAILABLE, tenorDays),
                          INVESTMENT_PRODUCT_UNAVAILABLE));
      case INSTANT_PAY ->
          productConfigRepository
              .findActiveConfigByProductNameForTenorAndAmount(
                  PRODUCT_NAME_INSTANT_VALUE_NOTE, tenorDays, amount)
              .orElseThrow(
                  () ->
                      new BadRequestException(
                          String.format(MSG_INSTANT_PAY_PRODUCT_UNAVAILABLE, tenorDays),
                          INVESTMENT_PRODUCT_UNAVAILABLE));
      case GOAL_VEST ->
          productConfigRepository
              .findActiveConfigByProductNameForTenorAndAmount(
                  PRODUCT_NAME_GOAL_VEST, tenorDays, amount)
              .orElseThrow(
                  () ->
                      new BadRequestException(
                          String.format(MSG_GOAL_VEST_PRODUCT_UNAVAILABLE, tenorDays),
                          INVESTMENT_PRODUCT_UNAVAILABLE));
      case STABLE_FUND ->
          productConfigRepository
              .findActiveConfigByProductNameForTenorAndAmount(
                  PRODUCT_NAME_STABLE_INCOME, tenorDays, amount)
              .or(
                  () ->
                      productConfigRepository.findActiveConfigByProductNameForTenorAndAmount(
                          PRODUCT_NAME_SECURED_INCOME, tenorDays, amount))
              .orElseThrow(
                  () ->
                      new BadRequestException(
                          String.format(MSG_STABLE_FUND_PRODUCT_UNAVAILABLE, tenorDays),
                          INVESTMENT_PRODUCT_UNAVAILABLE));
    };
  }

  private MoneyMarketDealDetailResponse requireDealDetail(FixedDepositInvestment investment) {
    if (investment.getDealId() == null) {
      throw new BadRequestException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND);
    }
    MoneyMarketDealDetailResponse detail =
        cbaInvestmentGateway.getMoneyMarketDealDetail(investment.getDealId());
    if (detail == null) {
      throw new BadRequestException(
          "Unable to fetch investment details from bank", RESOURCE_NOT_FOUND);
    }
    return detail;
  }

  private String resolveSettlementAccount(InvestmentUserProjection user) {
    return accountResolver.resolveSettlementAccount(user.getId());
  }
}

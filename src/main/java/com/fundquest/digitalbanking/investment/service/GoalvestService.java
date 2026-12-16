package com.fundquest.digitalbanking.investment.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.INVALID_REQUEST;

import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.investment.dto.InvestmentProjections;
import com.fundquest.digitalbanking.investment.dto.response.GoalvestPlanInfo;
import com.fundquest.digitalbanking.investment.dto.response.InvestmentSummaryResponse;
import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.entity.FixedDepositProductConfig;
import com.fundquest.digitalbanking.investment.entity.GoalvestContributionPlan;
import com.fundquest.digitalbanking.investment.enumeration.ContributionFrequency;
import com.fundquest.digitalbanking.investment.enumeration.GoalvestPlanStatus;
import com.fundquest.digitalbanking.investment.repository.GoalvestContributionPlanRepository;
import com.fundquest.digitalbanking.util.GoalvestScheduleCalculator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** GOAL_VEST ("Goalvest Note") rules: schedule validation, projections and plan persistence. */
@Service
@RequiredArgsConstructor
@Slf4j
public class GoalvestService {

  static final int MAX_START_DELAY_DAYS = 30;

  /** Schedule dates are business dates in Nigeria; must match the job service's zone. */
  static final ZoneId BUSINESS_ZONE = ZoneId.of("Africa/Lagos");

  private static final BigDecimal HUNDRED = new BigDecimal("100");
  private static final BigDecimal DAYS_IN_YEAR = new BigDecimal("365");

  private final GoalvestScheduleCalculator scheduleCalculator;
  private final GoalvestContributionPlanRepository planRepository;

  /** Validated, normalised schedule. Fields irrelevant to the frequency are null. */
  public record Schedule(
      BigDecimal contributionAmount,
      BigDecimal targetAmount,
      ContributionFrequency frequency,
      LocalDate startDate,
      LocalDate endDate) {

    /** Canonical string bound into the preview reference token. */
    public String tokenBinding() {
      return "gv:"
          + contributionAmount.stripTrailingZeros().toPlainString()
          + ":"
          + targetAmount.stripTrailingZeros().toPlainString()
          + ":"
          + frequency.name()
          + ":"
          + startDate
          + ":"
          + endDate;
    }
  }

  public record Projection(
      int numberOfContributions,
      LocalDate firstContributionDate,
      BigDecimal totalContributions,
      BigDecimal grossInterest,
      BigDecimal taxDeducted,
      BigDecimal netInterest,
      BigDecimal maturityAmount) {}

  public Schedule resolveSchedule(
      BigDecimal firstPayment,
      BigDecimal contributionAmount,
      BigDecimal targetAmount,
      ContributionFrequency frequency,
      LocalDate startDate,
      int tenorDays) {
    if (frequency == null) {
      throw bad("Contribution frequency is required for GoalVest");
    }
    boolean recurring = frequency == ContributionFrequency.MONTHLY;
    if (recurring && (contributionAmount == null || contributionAmount.signum() <= 0)) {
      throw bad("Contribution amount is required and must be greater than zero");
    }
    if (recurring) {
      if (targetAmount == null) {
        throw bad("Target amount is required for GoalVest");
      }
      if (targetAmount.compareTo(firstPayment) <= 0) {
        throw bad("Target amount must be greater than the first payment");
      }
    }
    LocalDate today = LocalDate.now(BUSINESS_ZONE);
    LocalDate start = startDate != null ? startDate : today;
    if (start.isBefore(today)) {
      throw bad("Start date cannot be in the past");
    }
    if (start.isAfter(today.plusDays(MAX_START_DELAY_DAYS))) {
      throw bad("Start date cannot be more than " + MAX_START_DELAY_DAYS + " days from today");
    }

    return new Schedule(
        recurring ? contributionAmount : BigDecimal.ZERO,
        recurring ? targetAmount : firstPayment,
        frequency,
        start,
        start.plusDays(tenorDays));
  }

  /** Last date a contribution may fall on: before maturity and within the plan's end date. */
  public LocalDate lastContributionDate(Schedule schedule, LocalDate maturityDate) {
    LocalDate beforeMaturity = maturityDate.minusDays(1);
    return schedule.endDate().isBefore(beforeMaturity) ? schedule.endDate() : beforeMaturity;
  }

  /** The first payment is taken at creation; a monthly plan's first top-up is 30 days after. */
  public LocalDate firstContributionDate(Schedule schedule, LocalDate maturityDate) {
    return scheduleCalculator.firstRunDate(
        schedule.frequency(), schedule.startDate(), lastContributionDate(schedule, maturityDate));
  }

  /**
   * Estimated whole-plan figures. {@code first} is the CBA-simulated interest on the first payment;
   * each later contribution earns simple interest from its date to maturity.
   */
  public Projection project(
      BigDecimal firstPayment,
      Schedule schedule,
      LocalDate maturityDate,
      FixedDepositProductConfig config,
      InvestmentProjections first) {
    LocalDate lastDate = lastContributionDate(schedule, maturityDate);
    LocalDate firstDate = firstContributionDate(schedule, maturityDate);
    List<LocalDate> dates =
        firstDate == null
            ? List.of()
            : scheduleCalculator.allRunDates(schedule.frequency(), schedule.startDate(), lastDate);

    BigDecimal contribution = schedule.contributionAmount();
    BigDecimal gross = first.getGrossInterest();
    for (LocalDate d : dates) {
      long days = ChronoUnit.DAYS.between(d, maturityDate);
      gross =
          gross.add(
              contribution
                  .multiply(config.getInterestRate())
                  .multiply(BigDecimal.valueOf(days))
                  .divide(HUNDRED.multiply(DAYS_IN_YEAR), 4, RoundingMode.HALF_UP));
    }
    BigDecimal tax =
        gross.multiply(config.getWithholdingTaxRate()).divide(HUNDRED, 4, RoundingMode.HALF_UP);
    BigDecimal net = gross.subtract(tax);
    BigDecimal totalContributions =
        firstPayment.add(contribution.multiply(BigDecimal.valueOf(dates.size())));
    return new Projection(
        dates.size(), firstDate, totalContributions, gross, tax, net, totalContributions.add(net));
  }

  @Transactional
  public GoalvestContributionPlan createPlan(
      FixedDepositInvestment investment, Schedule schedule, LocalDate maturityDate) {
    LocalDate next = firstContributionDate(schedule, maturityDate);

    GoalvestContributionPlan plan = new GoalvestContributionPlan();
    plan.setInvestmentId(investment.getId());
    plan.setUserId(investment.getUserId());
    plan.setContributionAmount(schedule.contributionAmount());
    plan.setTargetAmount(schedule.targetAmount());
    plan.setFrequency(schedule.frequency());
    plan.setStartDate(schedule.startDate());
    plan.setEndDate(schedule.endDate());
    plan.setNextRunDate(next);
    plan.setStatus(next == null ? GoalvestPlanStatus.COMPLETED : GoalvestPlanStatus.ACTIVE);
    return planRepository.save(plan);
  }

  /** Stops future contributions, e.g. after a full liquidation. No-op for non-GoalVest. */
  @Transactional
  public void cancelPlan(String investmentId) {
    planRepository
        .findByInvestmentId(investmentId)
        .filter(p -> p.getStatus() == GoalvestPlanStatus.ACTIVE)
        .ifPresent(
            p -> {
              p.setStatus(GoalvestPlanStatus.CANCELLED);
              p.setNextRunDate(null);
              planRepository.save(p);
              log.info("Cancelled GoalVest plan {} for investment {}", p.getId(), investmentId);
            });
  }

  @Transactional(readOnly = true)
  public GoalvestPlanInfo getPlanInfo(String investmentId, BigDecimal cbaPrincipal) {
    return planRepository
        .findByInvestmentId(investmentId)
        .map(plan -> toInfo(plan, cbaPrincipal))
        .orElse(null);
  }

  /** Adds target progress and schedule info to dashboard cards using one query for all plans. */
  @Transactional(readOnly = true)
  public List<InvestmentSummaryResponse> enrichSummaries(
      List<InvestmentSummaryResponse> summaries) {
    if (summaries.isEmpty()) {
      return summaries;
    }
    Map<String, GoalvestContributionPlan> plansByInvestment =
        planRepository
            .findByInvestmentIdIn(summaries.stream().map(InvestmentSummaryResponse::getId).toList())
            .stream()
            .collect(Collectors.toMap(GoalvestContributionPlan::getInvestmentId, p -> p));

    return summaries.stream()
        .map(
            s -> {
              GoalvestContributionPlan plan = plansByInvestment.get(s.getId());
              if (plan == null) {
                return s;
              }
              return s.toBuilder()
                  .targetAmount(plan.getTargetAmount())
                  .targetProgressPercent(progressPercent(s.getPrincipalAmount(), plan))
                  .contributionAmount(plan.getContributionAmount())
                  .contributionFrequency(plan.getFrequency())
                  .nextContributionDate(plan.getNextRunDate())
                  .build();
            })
        .toList();
  }

  private Integer progressPercent(BigDecimal saved, GoalvestContributionPlan plan) {
    if (saved == null || plan.getTargetAmount().signum() <= 0) {
      return 0;
    }
    int pct =
        saved
            .multiply(HUNDRED)
            .divide(plan.getTargetAmount(), 0, RoundingMode.DOWN)
            .min(HUNDRED)
            .intValue();
    return Math.max(pct, 0);
  }

  private GoalvestPlanInfo toInfo(GoalvestContributionPlan p, BigDecimal totalSaved) {
    return GoalvestPlanInfo.builder()
        .targetAmount(p.getTargetAmount())
        .contributionAmount(p.getContributionAmount())
        .frequency(p.getFrequency())
        .startDate(p.getStartDate())
        .endDate(p.getEndDate())
        .nextContributionDate(p.getNextRunDate())
        .status(p.getStatus())
        .successfulContributions(p.getSuccessfulCount())
        .missedContributions(p.getMissedCount())
        .totalSaved(totalSaved)
        .build();
  }

  private BadRequestException bad(String message) {
    return new BadRequestException(message, INVALID_REQUEST);
  }
}

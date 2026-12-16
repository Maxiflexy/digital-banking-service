package com.fundquest.digitalbanking.investment.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.kafka.InvestmentTopics.INVESTMENT_LIQUIDATION_REQUESTED;

import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.investment.dto.request.LiquidationOutcomeRequest;
import com.fundquest.digitalbanking.investment.dto.response.LiquidationRequestInfo;
import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.entity.InvestmentLiquidationRequest;
import com.fundquest.digitalbanking.investment.entity.InvestmentPartialWithdrawal;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import com.fundquest.digitalbanking.investment.enumeration.LiquidationRequestStatus;
import com.fundquest.digitalbanking.investment.enumeration.LiquidationType;
import com.fundquest.digitalbanking.investment.repository.FixedDepositInvestmentRepository;
import com.fundquest.digitalbanking.investment.repository.InvestmentLiquidationRequestRepository;
import com.fundquest.digitalbanking.investment.repository.InvestmentPartialWithdrawalRepository;
import com.fundquest.digitalbanking.kafka.dto.InvestmentLiquidationRequestedEvent;
import com.fundquest.digitalbanking.kafka.outbox.OutboxService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Liquidations are approved and executed by backoffice; this tracks each request until then. */
@Slf4j
@Service
@RequiredArgsConstructor
public class LiquidationRequestService {

  private final InvestmentLiquidationRequestRepository requestRepository;
  private final FixedDepositInvestmentRepository investmentRepository;
  private final InvestmentPartialWithdrawalRepository partialWithdrawalRepository;
  private final GoalvestService goalvestService;
  private final OutboxService outboxService;

  public void rejectIfPending(String investmentId) {
    requestRepository
        .findFirstByInvestmentIdAndStatus(investmentId, LiquidationRequestStatus.PENDING)
        .ifPresent(
            pending -> {
              throw pendingExists(pending.getType());
            });
  }

  /**
   * Saves a pending request and queues it for backoffice. The event goes through the outbox, so it
   * is only sent once this transaction commits and is retried until the broker accepts it.
   */
  @Transactional
  public InvestmentLiquidationRequest submit(
      FixedDepositInvestment investment,
      LiquidationType type,
      BigDecimal amount,
      String settlementAccount,
      String effectiveDate,
      String initiatedBy) {
    rejectIfPending(investment.getId());

    InvestmentLiquidationRequest request = new InvestmentLiquidationRequest();
    request.setInvestmentId(investment.getId());
    request.setUserId(investment.getUserId());
    request.setType(type);
    request.setAmount(amount);
    try {
      request = requestRepository.saveAndFlush(request);
    } catch (DataIntegrityViolationException e) {
      // A concurrent submission won the unique pending index.
      throw pendingExists(type);
    }

    InvestmentLiquidationRequestedEvent event =
        InvestmentLiquidationRequestedEvent.builder()
            .requestId(request.getId())
            .liquidationType(type.name())
            .userId(investment.getUserId())
            .investmentId(investment.getId())
            .productType(investment.getProductType().name())
            .planName(investment.getPlanName())
            .dealId(investment.getDealId())
            .customerId(investment.getCpId())
            .withdrawalAmount(amount)
            .settlementAccount(settlementAccount)
            .effectiveDate(effectiveDate)
            .initiatedBy(initiatedBy)
            .remark(investment.getPlanName())
            .requestedAt(OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
            .build();
    outboxService.publish(INVESTMENT_LIQUIDATION_REQUESTED, event.getInvestmentId(), event);

    log.info(
        "{} liquidation requested: requestId={} investmentId={}",
        type,
        request.getId(),
        investment.getId());
    return request;
  }

  /**
   * Applies the backoffice decision. Repeating the same outcome is a no-op, so backoffice can retry
   * safely.
   */
  @Transactional
  public LiquidationRequestInfo applyOutcome(String requestId, LiquidationOutcomeRequest outcome) {
    InvestmentLiquidationRequest request =
        requestRepository
            .findByIdForUpdate(requestId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    if (outcome.getStatus() == LiquidationRequestStatus.PENDING) {
      throw new BadRequestException("Status must be APPROVED, REJECTED or FAILED", INVALID_REQUEST);
    }
    if (request.getStatus() == outcome.getStatus()) {
      return toInfo(request);
    }
    if (request.getStatus() != LiquidationRequestStatus.PENDING) {
      throw new BadRequestException(
          "Liquidation request has already been resolved as " + request.getStatus(),
          INVALID_REQUEST);
    }

    if (outcome.getStatus() == LiquidationRequestStatus.APPROVED) {
      FixedDepositInvestment investment =
          investmentRepository
              .findById(request.getInvestmentId())
              .orElseThrow(
                  () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));
      if (request.getType() == LiquidationType.PARTIAL) {
        applyPartial(investment, request, outcome);
      } else {
        applyFull(investment, outcome);
      }
    } else {
      request.setFailureReason(outcome.getReason());
    }

    request.setStatus(outcome.getStatus());
    request.setTransactionReference(outcome.getTransactionReference());
    request.setResolvedAt(OffsetDateTime.now());
    log.info(
        "Liquidation request resolved: requestId={} status={}", requestId, request.getStatus());
    return toInfo(requestRepository.save(request));
  }

  @Transactional(readOnly = true)
  public LiquidationRequestInfo getLatest(String investmentId) {
    return requestRepository
        .findFirstByInvestmentIdOrderByCreatedAtDesc(investmentId)
        .map(this::toInfo)
        .orElse(null);
  }

  /** Latest request per investment, for list screens. */
  @Transactional(readOnly = true)
  public Map<String, LiquidationRequestInfo> getLatestByInvestment(
      Collection<String> investmentIds) {
    if (investmentIds.isEmpty()) {
      return Map.of();
    }
    return requestRepository.findByInvestmentIdInOrderByCreatedAtDesc(investmentIds).stream()
        .collect(
            Collectors.toMap(
                InvestmentLiquidationRequest::getInvestmentId,
                Function.<InvestmentLiquidationRequest>identity().andThen(this::toInfo),
                (latest, older) -> latest));
  }

  private void applyPartial(
      FixedDepositInvestment investment,
      InvestmentLiquidationRequest request,
      LiquidationOutcomeRequest outcome) {
    if (outcome.getRemainingPrincipal() == null) {
      throw new BadRequestException(
          "remainingPrincipal is required to approve a partial liquidation", INVALID_REQUEST);
    }
    investment.setPrincipalAmount(outcome.getRemainingPrincipal());
    investmentRepository.save(investment);

    InvestmentPartialWithdrawal withdrawal = new InvestmentPartialWithdrawal();
    withdrawal.setInvestmentId(investment.getId());
    withdrawal.setUserId(investment.getUserId());
    withdrawal.setAmount(request.getAmount());
    withdrawal.setPrincipalAfter(outcome.getRemainingPrincipal());
    withdrawal.setFees(outcome.getFees());
    withdrawal.setWithholdingTax(outcome.getWithholdingTax());
    withdrawal.setReference(outcome.getTransactionReference());
    withdrawal.setWithdrawalDate(today());
    partialWithdrawalRepository.save(withdrawal);
  }

  private void applyFull(FixedDepositInvestment investment, LiquidationOutcomeRequest outcome) {
    if (outcome.getNetPayout() == null) {
      throw new BadRequestException(
          "netPayout is required to approve a full liquidation", INVALID_REQUEST);
    }
    investment.setStatus(InvestmentStatus.LIQUIDATED);
    investment.setPrincipalAmount(BigDecimal.ZERO);
    investment.setLiquidationDate(today());
    investment.setLiquidationPayout(outcome.getNetPayout());
    investmentRepository.save(investment);
    goalvestService.cancelPlan(investment.getId());
  }

  private LocalDate today() {
    return LocalDate.now(ZoneId.of("Africa/Lagos"));
  }

  private LiquidationRequestInfo toInfo(InvestmentLiquidationRequest request) {
    return LiquidationRequestInfo.builder()
        .requestId(request.getId())
        .type(request.getType())
        .status(request.getStatus())
        .amount(request.getAmount())
        .failureReason(request.getFailureReason())
        .requestedAt(request.getCreatedAt())
        .resolvedAt(request.getResolvedAt())
        .build();
  }

  private BadRequestException pendingExists(LiquidationType pendingType) {
    return pendingType == LiquidationType.PARTIAL
        ? new BadRequestException(
            MSG_INVESTMENT_PARTIAL_LIQUIDATION_PENDING, INVESTMENT_PARTIAL_LIQUIDATION_PENDING)
        : new BadRequestException(
            MSG_INVESTMENT_FULL_LIQUIDATION_PENDING, INVESTMENT_FULL_LIQUIDATION_PENDING);
  }
}

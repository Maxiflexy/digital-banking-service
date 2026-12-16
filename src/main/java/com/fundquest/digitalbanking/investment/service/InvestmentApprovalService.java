package com.fundquest.digitalbanking.investment.service;

import com.fundquest.digitalbanking.gateway.CbaInvestmentGateway;
import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import com.fundquest.digitalbanking.investment.repository.FixedDepositInvestmentRepository;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvestmentApprovalService {

  private final CbaInvestmentGateway cbaInvestmentGateway;
  private final FixedDepositInvestmentRepository investmentRepository;

  @Async("taskExecutor")
  @Transactional
  public void approveAsync(String investmentId, String dealId, String coreBankingRef) {
    log.info("Approving deal async — investmentId={}, dealId={}", investmentId, dealId);
    FixedDepositInvestment investment =
        investmentRepository.findByIdWithProductConfig(investmentId).orElse(null);
    if (investment == null) {
      log.warn("Investment not found for async approval — investmentId={}", investmentId);
      return;
    }

    try {
      boolean approved = cbaInvestmentGateway.approveDeal(dealId, coreBankingRef);
      if (approved) {
        investment.setStatus(InvestmentStatus.ACTIVE);
        log.info("Deal approved — investmentId={}, dealId={}", investmentId, dealId);
      } else {
        investment.setStatus(InvestmentStatus.DISAPPROVED);
        log.warn(
            "Deal approval returned non-success — investmentId={}, dealId={}",
            investmentId,
            dealId);
      }
    } catch (Exception e) {
      investment.setStatus(InvestmentStatus.DISAPPROVED);
      log.error(
          "Deal approval failed — investmentId={}, dealId={}: {}",
          investmentId,
          dealId,
          e.getMessage());
    }

    investment.setLastSyncedAt(OffsetDateTime.now());
    investmentRepository.save(investment);
  }

  @Async("taskExecutor")
  @Transactional
  public void approveTopUpAsync(String investmentId, String dealId, String topUpRef) {
    log.info("Approving top-up async — investmentId={}, dealId={}", investmentId, dealId);
    FixedDepositInvestment investment =
        investmentRepository.findByIdWithProductConfig(investmentId).orElse(null);
    if (investment == null) {
      log.warn("Investment not found for async top-up approval — investmentId={}", investmentId);
      return;
    }
    try {
      boolean approved = cbaInvestmentGateway.approveTopUpDeal(dealId, topUpRef);
      if (approved) {
        log.info("Top-up approved — investmentId={}, dealId={}", investmentId, dealId);
      } else {
        log.warn(
            "Top-up approval returned non-success — investmentId={}, dealId={}",
            investmentId,
            dealId);
      }
    } catch (Exception e) {
      log.error(
          "Top-up approval failed — investmentId={}, dealId={}: {}",
          investmentId,
          dealId,
          e.getMessage());
    }
    investment.setLastSyncedAt(OffsetDateTime.now());
    investmentRepository.save(investment);
  }

  @Async("taskExecutor")
  @Transactional
  public void approvePartialLiquidationAsync(String investmentId, String dealId, String ref) {
    log.info(
        "Approving partial liquidation async — investmentId={}, dealId={}", investmentId, dealId);
    FixedDepositInvestment investment =
        investmentRepository.findByIdWithProductConfig(investmentId).orElse(null);
    if (investment == null) {
      log.warn(
          "Investment not found for async partial liquidation approval — investmentId={}",
          investmentId);
      return;
    }
    try {
      boolean approved = cbaInvestmentGateway.approvePartialLiquidation(dealId, ref);
      if (approved) {
        log.info("Partial liquidation approved — investmentId={}, dealId={}", investmentId, dealId);
      } else {
        log.warn(
            "Partial liquidation approval returned non-success — investmentId={}, dealId={}",
            investmentId,
            dealId);
      }
    } catch (Exception e) {
      log.error(
          "Partial liquidation approval failed — investmentId={}, dealId={}: {}",
          investmentId,
          dealId,
          e.getMessage());
    }
    investment.setLastSyncedAt(OffsetDateTime.now());
    investmentRepository.save(investment);
  }

  @Async("taskExecutor")
  @Transactional
  public void approveFullLiquidationAsync(String investmentId, String dealId, String ref) {
    log.info("Approving full liquidation async — investmentId={}, dealId={}", investmentId, dealId);
    FixedDepositInvestment investment =
        investmentRepository.findByIdWithProductConfig(investmentId).orElse(null);
    if (investment == null) {
      log.warn(
          "Investment not found for async full liquidation approval — investmentId={}",
          investmentId);
      return;
    }
    try {
      boolean approved = cbaInvestmentGateway.approveFullLiquidation(dealId, ref);
      if (approved) {
        log.info("Full liquidation approved — investmentId={}, dealId={}", investmentId, dealId);
      } else {
        log.warn(
            "Full liquidation approval returned non-success — investmentId={}, dealId={}",
            investmentId,
            dealId);
      }
    } catch (Exception e) {
      log.error(
          "Full liquidation approval failed — investmentId={}, dealId={}: {}",
          investmentId,
          dealId,
          e.getMessage());
    }
    investment.setLastSyncedAt(OffsetDateTime.now());
    investmentRepository.save(investment);
  }
}

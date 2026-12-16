package com.fundquest.digitalbanking.investment.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;

import com.fundquest.digitalbanking.gateway.dto.CustomerInvestmentsResponse;
import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.entity.FixedDepositProductConfig;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentProductType;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import com.fundquest.digitalbanking.investment.repository.FixedDepositInvestmentRepository;
import com.fundquest.digitalbanking.investment.repository.FixedDepositProductConfigRepository;
import com.fundquest.digitalbanking.repository.projection.InvestmentUserProjection;
import com.fundquest.digitalbanking.util.DateUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvestmentSyncService {

  private final FixedDepositInvestmentRepository investmentRepository;
  private final FixedDepositProductConfigRepository productConfigRepository;
  private final InvestmentAccountResolver accountResolver;

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public List<FixedDepositInvestment> syncMissingCbaDeals(
      List<CustomerInvestmentsResponse.DealEntry> deals,
      String userId,
      String cpId,
      InvestmentUserProjection user) {

    List<String> dealIds =
        deals.stream()
            .map(CustomerInvestmentsResponse.DealEntry::getDealId)
            .collect(Collectors.toList());
    Map<String, FixedDepositInvestment> alreadyExists =
        investmentRepository.findByUserIdAndDealIdIn(userId, dealIds).stream()
            .collect(Collectors.toMap(FixedDepositInvestment::getDealId, i -> i, (a, b) -> a));

    String settlementAccount = null;
    List<FixedDepositInvestment> synced = new ArrayList<>();

    for (CustomerInvestmentsResponse.DealEntry deal : deals) {
      if (alreadyExists.containsKey(deal.getDealId())) continue;

      InvestmentProductType dealProductType = resolveProductType(deal.getProductName());
      if (dealProductType == null) {
        log.debug(
            "Skipping CBA deal sync — unrecognised productName={} dealId={}",
            deal.getProductName(),
            deal.getDealId());
        continue;
      }

      FixedDepositProductConfig config = resolveConfig(dealProductType, deal.getProductName());
      if (config == null) {
        log.debug(
            "Skipping CBA deal sync — no active config for productType={} dealId={}",
            dealProductType,
            deal.getDealId());
        continue;
      }

      if (settlementAccount == null) {
        try {
          settlementAccount = resolveSettlementAccount(user);
        } catch (Exception e) {
          log.warn(
              "Cannot resolve settlement account for CBA deal sync userId={}: {}",
              userId,
              e.getMessage());
          break;
        }
      }

      InvestmentStatus status =
          switch (deal.getDealStatus() != null ? deal.getDealStatus().toLowerCase() : "") {
            case "matured" -> InvestmentStatus.MATURED;
            case "liquidated" -> InvestmentStatus.LIQUIDATED;
            default -> InvestmentStatus.ACTIVE;
          };

      FixedDepositInvestment investment = new FixedDepositInvestment();
      investment.setUserId(userId);
      investment.setCpId(cpId);
      investment.setDealId(deal.getDealId());
      investment.setProductConfig(config);
      investment.setProductType(dealProductType);
      investment.setPlanName(deal.getProductName());
      investment.setSettlementAccount(settlementAccount);
      investment.setStatus(status);
      investment.setAutoRollover(false);
      investment.setInterestAtMaturity(false);
      if (deal.getMaturityDate() != null) {
        try {
          investment.setMaturityDate(DateUtil.parseCbaDate(deal.getMaturityDate()));
        } catch (Exception ignored) {
        }
      }

      try {
        synced.add(investmentRepository.save(investment));
        log.info(
            "Synced CBA deal dealId={} userId={} productType={}",
            deal.getDealId(),
            userId,
            investment.getProductType());
      } catch (Exception e) {
        log.warn("Failed to save synced CBA deal dealId={}: {}", deal.getDealId(), e.getMessage());
      }
    }
    return synced;
  }

  public InvestmentProductType resolveProductType(String cbaProductName) {
    if (cbaProductName == null) return null;
    String n = cbaProductName.replaceAll("\\s+", "").toLowerCase();
    if (n.contains("questvault")) return InvestmentProductType.QUEST_LOCK;
    if (n.contains("instantvalue")) return InvestmentProductType.INSTANT_PAY;
    if (n.contains("secured") || n.contains("stable")) return InvestmentProductType.STABLE_FUND;
    if (n.contains("goalvest")) return InvestmentProductType.GOAL_VEST;
    if (n.contains("queststash")) return InvestmentProductType.QUEST_SAVE;
    return null;
  }

  private FixedDepositProductConfig resolveConfig(
      InvestmentProductType type, String cbaProductName) {
    if (type == InvestmentProductType.QUEST_SAVE) {
      return productConfigRepository
          .findFirstByProductNameNotInAndIsActiveTrue(
              List.of(
                  PRODUCT_NAME_QUEST_VAULT,
                  PRODUCT_NAME_INSTANT_VALUE_NOTE,
                  PRODUCT_NAME_SECURED_INCOME,
                  PRODUCT_NAME_STABLE_INCOME,
                  PRODUCT_NAME_GOAL_VEST))
          .orElse(null);
    }
    if (type == InvestmentProductType.GOAL_VEST) {
      return productConfigRepository
          .findFirstByProductNameAndIsActiveTrue(PRODUCT_NAME_GOAL_VEST)
          .orElse(null);
    }
    String localProductName = resolveLocalProductName(cbaProductName);
    if (localProductName == null) return null;
    return productConfigRepository
        .findFirstByProductNameAndIsActiveTrue(localProductName)
        .orElse(null);
  }

  public String resolveLocalProductName(String cbaProductName) {
    InvestmentProductType type = resolveProductType(cbaProductName);
    if (type == null) return null;
    return switch (type) {
      case QUEST_LOCK -> PRODUCT_NAME_QUEST_VAULT;
      case INSTANT_PAY -> PRODUCT_NAME_INSTANT_VALUE_NOTE;
      case STABLE_FUND -> {
        String n = cbaProductName.replaceAll("\\s+", "").toLowerCase();
        yield n.contains("stable") ? PRODUCT_NAME_STABLE_INCOME : PRODUCT_NAME_SECURED_INCOME;
      }
      default -> null;
    };
  }

  private String resolveSettlementAccount(InvestmentUserProjection user) {
    return accountResolver.resolveSettlementAccount(user.getId());
  }
}

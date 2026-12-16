package com.fundquest.digitalbanking.investment.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

import com.fundquest.digitalbanking.account.service.UserAccountResolver;
import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentProductType;
import com.fundquest.digitalbanking.models.enumeration.AccountStatus;
import com.fundquest.digitalbanking.models.enumeration.AccountTier;
import com.fundquest.digitalbanking.models.enumeration.AccountType;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccount;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InvestmentAccountResolver {

  private static final AccountType SETTLEMENT_ACCOUNT_TYPE = AccountType.QUEST_PAY;

  private final UserAccountResolver userAccountResolver;

  public String resolveSettlementAccount(String userId) {
    return findActiveSettlementAccount(userId, InvestmentProductType.STABLE_FUND, a -> true)
        .accountNumber();
  }

  public String requireTier3SettlementAccount(String userId) {
    return requireTier3SettlementAccount(userId, InvestmentProductType.STABLE_FUND);
  }

  public String requireTier3SettlementAccount(String userId, InvestmentProductType productType) {
    ProfileAccount account =
        findActiveSettlementAccount(userId, productType, a -> a.tier() == AccountTier.TIER_3);
    if (account.tier() != AccountTier.TIER_3) {
      throw new BadRequestException(MSG_INVESTMENT_REQUIRES_TIER3, INVESTMENT_REQUIRES_TIER3);
    }
    return account.accountNumber();
  }

  private ProfileAccount findActiveSettlementAccount(
      String userId, InvestmentProductType productType, Predicate<ProfileAccount> expected) {
    boolean goalVest = productType == InvestmentProductType.GOAL_VEST;
    AccountType accountType = goalVest ? AccountType.GOAL_VEST : SETTLEMENT_ACCOUNT_TYPE;
    Predicate<ProfileAccount> usable =
        a -> a.status() == AccountStatus.ACTIVE && a.accountNumber() != null;
    return userAccountResolver
        .findAccount(userId, accountType, usable.and(expected))
        .filter(usable)
        .orElseThrow(
            () ->
                goalVest
                    ? new BadRequestException(
                        MSG_GOALVEST_ACCOUNT_REQUIRED, GOALVEST_ACCOUNT_REQUIRED)
                    : new BadRequestException(MSG_ACCOUNT_NOT_FOUND, ACCOUNT_NOT_FOUND));
  }

  public void requireTier3(String userId) {
    requireTier3SettlementAccount(userId);
  }
}

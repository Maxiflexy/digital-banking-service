package com.fundquest.digitalbanking.usermanagement.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.CUSTOMER_LINKAGE_NOT_FOUND;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.MSG_CUSTOMER_LINKAGE_NOT_FOUND;
import static com.fundquest.digitalbanking.models.enumeration.AccountStatus.ACTIVE;
import static com.fundquest.digitalbanking.models.enumeration.AccountType.GOAL_VEST;
import static com.fundquest.digitalbanking.models.enumeration.AccountType.QUEST_PAY;

import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.models.enumeration.AccountStatus;
import com.fundquest.digitalbanking.models.enumeration.AccountTier;
import com.fundquest.digitalbanking.models.enumeration.AccountType;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccount;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccounts;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.fundquest.account.client.generated.model.Account;
import org.springframework.stereotype.Component;

@Component
public class UserProfileAccountResolver {

  private static final int QUEST_PAY_CBA_PRODUCT_ID = 35;
  private static final int GOAL_VEST_CBA_PRODUCT_ID = 38;

  private static final Comparator<ProfileAccount> OLDEST_FIRST =
      Comparator.comparing(
              ProfileAccount::createdAt, Comparator.nullsLast(Comparator.naturalOrder()))
          .thenComparing(
              ProfileAccount::accountId, Comparator.nullsLast(Comparator.naturalOrder()));
  private static final Comparator<ProfileAccount> PROFILE_ACCOUNT_ORDER =
      Comparator.comparing((ProfileAccount account) -> account.status() != ACTIVE)
          .thenComparing(OLDEST_FIRST);

  public ProfileAccounts resolve(List<Account> accountRecords) {

    if (accountRecords == null || accountRecords.stream().anyMatch(Objects::isNull)) {
      throw new ResourceNotFoundException(
          MSG_CUSTOMER_LINKAGE_NOT_FOUND, CUSTOMER_LINKAGE_NOT_FOUND);
    }

    List<ProfileAccount> accounts =
        accountRecords.stream().map(this::toProfileAccount).filter(Objects::nonNull).toList();

    List<ProfileAccount> questPayAccounts = selectAccounts(accounts, QUEST_PAY);
    List<ProfileAccount> goalVestAccounts = selectAccounts(accounts, GOAL_VEST);

    return new ProfileAccounts(
        firstOrNull(questPayAccounts),
        firstOrNull(goalVestAccounts),
        questPayAccounts,
        goalVestAccounts);
  }

  private List<ProfileAccount> selectAccounts(
      List<ProfileAccount> accounts, AccountType accountType) {

    return accounts.stream()
        .filter(account -> account.accountType() == accountType)
        .sorted(PROFILE_ACCOUNT_ORDER)
        .toList();
  }

  private ProfileAccount firstOrNull(List<ProfileAccount> accounts) {

    return accounts.isEmpty() ? null : accounts.getFirst();
  }

  private ProfileAccount toProfileAccount(Account account) {

    AccountType accountType = toAccountType(account.getCbaProductId());
    if (accountType == null) {
      return null;
    }

    return new ProfileAccount(
        account.getId(),
        account.getAccountNumber(),
        account.getAccountName(),
        accountType,
        account.getStatus() == null ? null : AccountStatus.valueOf(account.getStatus().toString()),
        account.getTier() == null || account.getTier().getName() == null
            ? null
            : AccountTier.valueOf(account.getTier().getName().toString()),
        account.getCreatedAt() == null ? null : account.getCreatedAt().toInstant());
  }

  private AccountType toAccountType(Integer productId) {

    if (productId == null) {
      return null;
    }

    return switch (productId) {
      case QUEST_PAY_CBA_PRODUCT_ID -> QUEST_PAY;
      case GOAL_VEST_CBA_PRODUCT_ID -> GOAL_VEST;
      default -> null;
    };
  }
}

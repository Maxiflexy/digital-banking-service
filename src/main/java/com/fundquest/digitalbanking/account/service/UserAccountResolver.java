package com.fundquest.digitalbanking.account.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.models.enumeration.AccountType.GOAL_VEST;
import static com.fundquest.digitalbanking.models.enumeration.AccountType.QUEST_PAY;

import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.enumeration.AccountStatus;
import com.fundquest.digitalbanking.models.enumeration.AccountType;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccount;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccounts;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class UserAccountResolver {

  private final UserRepository userRepository;
  private final AccountServiceLookup accountServiceLookup;

  public Optional<ProfileAccount> findPrimaryAccount(String userId) {
    return findAccount(userId, QUEST_PAY);
  }

  public Optional<ProfileAccount> findTierUpgradeAccount(String userId) {
    return findPrimaryAccount(userId)
        .filter(a -> a.status() != AccountStatus.CLOSED)
        .or(() -> findAccount(userId, GOAL_VEST));
  }

  public Optional<ProfileAccount> findAccount(String userId, AccountType accountType) {
    return findAccount(userId, accountType, account -> true);
  }

  public Optional<ProfileAccount> findAccount(
      String userId, AccountType accountType, Predicate<ProfileAccount> expected) {
    String customerCode = customerCode(userId).orElse(null);
    if (customerCode == null) {
      return Optional.empty();
    }
    Optional<ProfileAccount> cached = accountServiceLookup.get(customerCode).primary(accountType);
    if (cached.filter(expected).isPresent()) {
      return cached;
    }
    return accountServiceLookup.refresh(customerCode).primary(accountType);
  }

  public List<ProfileAccount> findCurrentAccounts(String userId) {
    return customerCode(userId)
        .map(accountServiceLookup::refresh)
        .map(ProfileAccounts::all)
        .orElse(List.of());
  }

  public void evict(String userId) {
    if (userId != null) {
      customerCode(userId).ifPresent(accountServiceLookup::evict);
    }
  }

  public ProfileAccount requirePrimaryAccount(String userId) {
    return findAccount(userId, QUEST_PAY, a -> a.accountNumber() != null)
        .filter(a -> a.accountNumber() != null)
        .orElseThrow(() -> new BadRequestException(MSG_ACCOUNT_NOT_FOUND, ACCOUNT_NOT_FOUND));
  }

  public String requirePrimaryAccountNumber(String userId) {
    return requirePrimaryAccount(userId).accountNumber();
  }

  public String requireOwnedAccountNumber(String userId, String accountNumber) {
    Predicate<ProfileAccount> matches = a -> accountNumber.equals(a.accountNumber());
    boolean owned =
        customerCode(userId)
            .map(
                code ->
                    accountServiceLookup.get(code).all().stream().anyMatch(matches)
                        || accountServiceLookup.refresh(code).all().stream().anyMatch(matches))
            .orElse(false);
    if (!owned) {
      throw new BadRequestException(MSG_ACCOUNT_NOT_FOUND, ACCOUNT_NOT_FOUND);
    }
    return accountNumber;
  }

  private Optional<String> customerCode(String userId) {
    return userRepository
        .findById(userId)
        .map(User::getCbaCustomerCode)
        .filter(StringUtils::hasText);
  }
}

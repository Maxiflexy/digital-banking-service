package com.fundquest.digitalbanking.usermanagement.dto;

import com.fundquest.digitalbanking.models.enumeration.AccountType;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public record ProfileAccounts(
    ProfileAccount questPay,
    ProfileAccount goalVest,
    List<ProfileAccount> questPayAccounts,
    List<ProfileAccount> goalVestAccounts) {

  public static ProfileAccounts empty() {
    return new ProfileAccounts(null, null, List.of(), List.of());
  }

  public Optional<ProfileAccount> primary(AccountType accountType) {
    return Optional.ofNullable(accountType == AccountType.GOAL_VEST ? goalVest : questPay);
  }

  public List<ProfileAccount> all() {
    return Stream.concat(questPayAccounts.stream(), goalVestAccounts.stream()).toList();
  }

  public boolean hasNone() {
    return questPayAccounts.isEmpty() && goalVestAccounts.isEmpty();
  }
}

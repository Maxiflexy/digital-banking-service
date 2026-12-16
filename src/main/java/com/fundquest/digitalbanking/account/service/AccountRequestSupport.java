package com.fundquest.digitalbanking.account.service;

import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.enumeration.AccountTier;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccount;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class AccountRequestSupport {

  private AccountRequestSupport() {}

  static AccountTier highestTier(List<ProfileAccount> accounts) {
    return accounts.stream()
        .map(ProfileAccount::tier)
        .filter(Objects::nonNull)
        .max(Comparator.naturalOrder())
        .orElse(AccountTier.TIER_1);
  }

  static String accountName(User user) {
    return Stream.of(user.getFirstName(), user.getMiddleName(), user.getLastName())
        .filter(part -> part != null && !part.isBlank())
        .map(String::trim)
        .collect(Collectors.joining(" "));
  }
}

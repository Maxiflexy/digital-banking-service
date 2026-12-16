package com.fundquest.digitalbanking.usermanagement.dto;

import com.fundquest.digitalbanking.models.enumeration.AccountStatus;
import com.fundquest.digitalbanking.models.enumeration.AccountTier;
import com.fundquest.digitalbanking.models.enumeration.AccountType;
import java.time.Instant;

public record ProfileAccount(
    String accountId,
    String accountNumber,
    String accountName,
    AccountType accountType,
    AccountStatus status,
    AccountTier tier,
    Instant createdAt) {}

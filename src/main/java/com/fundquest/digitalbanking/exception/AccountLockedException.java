package com.fundquest.digitalbanking.exception;

import java.time.OffsetDateTime;
import lombok.Getter;

@Getter
public class AccountLockedException extends DigitalBankingException {

  private final long lockoutDurationSeconds;
  private final OffsetDateTime lockoutExpiresAt;

  public AccountLockedException(String message, String errorCode, long lockoutDurationSeconds) {
    super(message, errorCode);
    this.lockoutDurationSeconds = lockoutDurationSeconds;
    this.lockoutExpiresAt = OffsetDateTime.now().plusSeconds(lockoutDurationSeconds);
  }
}

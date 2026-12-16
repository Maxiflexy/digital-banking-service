package com.fundquest.digitalbanking.exception;

import lombok.Getter;

@Getter
public class AuthenticationException extends DigitalBankingException {

  private final Integer attemptsLeft;

  public AuthenticationException(String message, String errorCode) {
    super(message, errorCode);
    this.attemptsLeft = null;
  }

  public AuthenticationException(String message, String errorCode, int attemptsLeft) {
    super(message, errorCode);
    this.attemptsLeft = attemptsLeft;
  }

  public AuthenticationException(String message, String errorCode, Throwable cause) {
    super(message, errorCode, cause);
    this.attemptsLeft = null;
  }
}

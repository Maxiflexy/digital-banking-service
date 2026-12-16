package com.fundquest.digitalbanking.exception;

import lombok.Getter;

@Getter
public class DigitalBankingException extends RuntimeException {

  private final String errorCode;

  public DigitalBankingException(String message, String errorCode) {
    super(message);
    this.errorCode = errorCode;
  }

  public DigitalBankingException(String message, String errorCode, Throwable cause) {
    super(message, cause);
    this.errorCode = errorCode;
  }
}

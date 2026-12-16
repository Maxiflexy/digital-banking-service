package com.fundquest.digitalbanking.exception;

public class RateLimitException extends DigitalBankingException {

  public RateLimitException(String message, String errorCode) {
    super(message, errorCode);
  }

  public RateLimitException(String message, String errorCode, Throwable cause) {
    super(message, errorCode, cause);
  }
}

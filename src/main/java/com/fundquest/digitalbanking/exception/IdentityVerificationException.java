package com.fundquest.digitalbanking.exception;

public class IdentityVerificationException extends DigitalBankingException {

  public IdentityVerificationException(String message, String errorCode) {
    super(message, errorCode);
  }

  public IdentityVerificationException(String message, String errorCode, Throwable cause) {
    super(message, errorCode, cause);
  }
}

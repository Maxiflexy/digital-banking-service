package com.fundquest.digitalbanking.exception;

public class RegistrationException extends DigitalBankingException {

  public RegistrationException(String message, String errorCode) {
    super(message, errorCode);
  }

  public RegistrationException(String message, String errorCode, Throwable cause) {
    super(message, errorCode, cause);
  }
}

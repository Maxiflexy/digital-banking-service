package com.fundquest.digitalbanking.exception;

public class SessionException extends DigitalBankingException {

  public SessionException(String message, String errorCode) {
    super(message, errorCode);
  }

  public SessionException(String message, String errorCode, Throwable cause) {
    super(message, errorCode, cause);
  }
}

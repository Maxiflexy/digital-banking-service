package com.fundquest.digitalbanking.exception;

public class BadRequestException extends DigitalBankingException {

  public BadRequestException(String message, String errorCode) {
    super(message, errorCode);
  }

  public BadRequestException(String message, String errorCode, Throwable cause) {
    super(message, errorCode, cause);
  }
}

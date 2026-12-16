package com.fundquest.digitalbanking.exception;

import lombok.Getter;

@Getter
public class AddressVerificationException extends RuntimeException {

  private final String errorCode;

  public AddressVerificationException(String message, String errorCode) {
    super(message);
    this.errorCode = errorCode;
  }
}

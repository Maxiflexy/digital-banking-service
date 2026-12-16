package com.fundquest.digitalbanking.exception;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

public class ResourceNotFoundException extends DigitalBankingException {

  public ResourceNotFoundException(String message) {
    super(message, RESOURCE_NOT_FOUND);
  }

  public ResourceNotFoundException(String message, String errorCode) {
    super(message, errorCode);
  }
}

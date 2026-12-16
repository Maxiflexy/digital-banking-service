package com.fundquest.digitalbanking.exception;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.CUSTOMER_LINKAGE_NOT_FOUND;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.MSG_CUSTOMER_LINKAGE_NOT_FOUND;

public class CustomerLinkageException extends DigitalBankingException {

  public CustomerLinkageException() {
    super(MSG_CUSTOMER_LINKAGE_NOT_FOUND, CUSTOMER_LINKAGE_NOT_FOUND);
  }
}

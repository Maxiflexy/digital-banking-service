package com.fundquest.digitalbanking.investment.enumeration;

public enum LiquidationRequestStatus {
  PENDING,
  APPROVED,
  /** Backoffice declined the request; the CBA was not called. */
  REJECTED,
  /** The request was approved or sent, but could not be completed. */
  FAILED
}

package com.fundquest.digitalbanking.provider.vas.impl.coralpay.service;

import lombok.experimental.UtilityClass;

@UtilityClass
public class CoralPayConstant {

  public static final String BILLER_GROUPS_PATH = "/biller-groups";
  public static final String BILLERS_BY_GROUP_ID_PATH = "/billers/group/{groupId}";
  public static final String BILLERS_BY_GROUP_SLUG_PATH = "/billers/group/slug/{groupSlug}";
  public static final String PACKAGES_BY_BILLER_ID_PATH = "/packages/biller/{billerId}";
  public static final String PACKAGES_BY_BILLER_SLUG_PATH = "/packages/biller/slug/{billerSlug}";
  public static final String CUSTOMER_LOOKUP_PATH = "/transactions/customer-lookup";
  public static final String PROCESS_PAYMENT_PATH = "/transactions/process-payment";
  public static final String PAYMENT_LOOKUP_PATH = "/transactions/payment-lookup";
  public static final String PAYMENT_REVERSAL_PATH = "/transactions/notify-payment-reversal";

  /** ISO 8583 response code for success. */
  public static final String RC_SUCCESS = "00";

  /** Transaction pending — requery at intervals, do NOT reverse funds. */
  public static final String RC_PENDING = "09";

  /** Awaiting biller confirmation — requery at intervals, do NOT reverse funds. */
  public static final String RC_AWAITING_PROVIDER = "68";

  /** System malfunction — do NOT reverse funds. */
  public static final String RC_SYSTEM_MALFUNCTION = "96";

  /** Customer not found at biller. */
  public static final String RC_NOT_FOUND = "25";

  /** Vend failed. */
  public static final String RC_FAILED = "06";

  public static final String VEND_STATUS_CONFIRMED = "CONFIRMED";
  public static final String VEND_STATUS_PENDING = "PENDING";
  public static final String VEND_STATUS_FAILED = "FAILED";
  public static final String VEND_STATUS_AWAITING_PROVIDER = "AWAITING_SERVICE_PROVIDER";

  public static final String DEFAULT_CHANNEL = "MOBILE";
}

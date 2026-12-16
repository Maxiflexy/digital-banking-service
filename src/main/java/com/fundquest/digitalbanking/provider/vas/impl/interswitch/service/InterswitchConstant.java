package com.fundquest.digitalbanking.provider.vas.impl.interswitch.service;

import lombok.experimental.UtilityClass;

@UtilityClass
public class InterswitchConstant {

  public static final String TOKEN_PATH = "/oauth/token";
  public static final String CATEGORIES_PATH = "/services/categories";
  public static final String SERVICES_PATH = "/services";
  public static final String PAYMENT_ITEMS_PATH = "/services/options";
  public static final String VALIDATE_CUSTOMERS_PATH = "/Transactions/validatecustomers";
  public static final String TRANSACTIONS_PATH = "/Transactions";

  public static final String RC_SUCCESS = "90000";
  public static final String STATUS_COMPLETED = "Completed";

  /** Token refresh buffer — refresh 5 minutes before actual expiry. */
  public static final long TOKEN_REFRESH_BUFFER_MS = 5 * 60 * 1000L;
}

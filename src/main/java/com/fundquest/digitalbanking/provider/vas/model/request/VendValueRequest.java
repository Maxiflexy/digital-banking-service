package com.fundquest.digitalbanking.provider.vas.model.request;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VendValueRequest {

  /** Unique reference from the payment gateway after debiting the customer. */
  private String paymentReference;

  private String customerId;

  /** Required when an orderId was returned from customer lookup. */
  private String orderId;

  private Long packageId;
  private String packageSlug;

  /** Payment channel — e.g. MOBILE, WEB, POS. */
  private String channel;

  /** Not required for DSTV/GOTV which have fixed package amounts. */
  private BigDecimal amount;

  private String customerName;
  private String phoneNumber;
  private String email;
  private String accountNumber;
}

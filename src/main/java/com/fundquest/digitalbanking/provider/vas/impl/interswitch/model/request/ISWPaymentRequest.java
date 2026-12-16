package com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ISWPaymentRequest {

  @JsonProperty("TerminalId")
  private String terminalId;

  private String paymentCode;
  private String customerId;
  private String customerMobile;
  private String customerEmail;

  /** Amount in kobo as a string, e.g. "500000" for ₦5,000. */
  private String amount;

  /** Max 20 characters. */
  private String requestReference;
}

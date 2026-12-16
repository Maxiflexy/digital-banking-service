package com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ISWPaymentItem {

  @JsonProperty("Id")
  private String id;

  @JsonProperty("Name")
  private String name;

  @JsonProperty("PaymentCode")
  private String paymentCode;

  /** Amount in kobo. "0" means user-entered (AmountType 0). */
  @JsonProperty("Amount")
  private String amount;

  @JsonProperty("IsAmountFixed")
  private boolean amountFixed;

  @JsonProperty("BillerId")
  private String billerId;

  @JsonProperty("AmountType")
  private int amountType;
}

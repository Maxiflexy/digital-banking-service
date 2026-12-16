package com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ISWPaymentItemsResponse {

  @JsonProperty("PaymentItems")
  private List<ISWPaymentItem> paymentItems;

  @JsonProperty("ResponseCode")
  private String responseCode;

  @JsonProperty("ResponseCodeGrouping")
  private String responseCodeGrouping;
}

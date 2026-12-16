package com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ISWValidateCustomerRequest {

  private List<ISWCustomerEntry> customers;

  @JsonProperty("TerminalId")
  private String terminalId;

  @Data
  @Builder
  public static class ISWCustomerEntry {

    @JsonProperty("PaymentCode")
    private String paymentCode;

    @JsonProperty("CustomerId")
    private String customerId;
  }
}

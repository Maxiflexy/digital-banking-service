package com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ISWPageFlowInfo {

  @JsonProperty("PerformInquiry")
  private boolean performInquiry;

  @JsonProperty("UsesPaymentItems")
  private boolean usesPaymentItems;
}

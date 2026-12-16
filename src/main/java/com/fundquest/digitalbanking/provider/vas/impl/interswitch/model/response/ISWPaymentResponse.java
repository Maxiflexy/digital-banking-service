package com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ISWPaymentResponse {

  @JsonProperty("TransactionRef")
  private String transactionRef;

  /** Electricity/meter token. Present for prepaid utility payments. */
  @JsonProperty("RechargePIN")
  private String rechargePIN;

  /** Raw token detail string: "Pin:...;Units:55.9;Tax:...". */
  @JsonProperty("PhcnTokenDetails")
  private String phcnTokenDetails;

  /** Amount actually processed, in kobo. */
  @JsonProperty("ApprovedAmount")
  private String approvedAmount;

  @JsonProperty("AdditionalInfo")
  private Map<String, String> additionalInfo;

  @JsonProperty("ResponseCode")
  private String responseCode;

  @JsonProperty("ResponseDescription")
  private String responseDescription;

  @JsonProperty("ResponseCodeGrouping")
  private String responseCodeGrouping;
}

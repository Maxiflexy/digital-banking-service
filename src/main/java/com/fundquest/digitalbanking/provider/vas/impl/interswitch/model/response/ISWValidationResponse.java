package com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ISWValidationResponse {

  @JsonProperty("Customers")
  private List<ISWCustomerValidation> customers;

  @JsonProperty("ResponseCode")
  private String responseCode;

  @JsonProperty("ResponseCodeGrouping")
  private String responseCodeGrouping;

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class ISWCustomerValidation {

    @JsonProperty("PaymentCode")
    private String paymentCode;

    @JsonProperty("CustomerId")
    private String customerId;

    @JsonProperty("ResponseCode")
    private String responseCode;

    @JsonProperty("FullName")
    private String fullName;

    @JsonProperty("Address")
    private String address;

    /** Amount in kobo. */
    @JsonProperty("Amount")
    private Long amount;

    @JsonProperty("AmountType")
    private int amountType;

    @JsonProperty("Surcharge")
    private Long surcharge;
  }
}

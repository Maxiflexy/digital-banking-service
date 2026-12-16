package com.fundquest.digitalbanking.identityverification.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UtilityBillVerificationData {

  private String status;
  private String street;
  private String city;
  private String state;
  private String country;

  @JsonProperty("full_name")
  private String fullName;

  @JsonProperty("meter_number")
  private String meterNumber;

  @JsonProperty("provider_name")
  private String providerName;

  @JsonProperty("bill_issue_date")
  private String billIssueDate;

  @JsonProperty("amount_paid")
  private String amountPaid;

  @JsonProperty("is_recent")
  private Boolean isRecent;
}

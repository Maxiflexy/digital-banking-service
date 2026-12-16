package com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ISWTransactionStatusResponse {

  private String amount;
  private String status;
  private String requestReference;
  private String transactionRef;
  private String transactionResponseCode;
  private String surcharge;
  private String paymentDate;
}

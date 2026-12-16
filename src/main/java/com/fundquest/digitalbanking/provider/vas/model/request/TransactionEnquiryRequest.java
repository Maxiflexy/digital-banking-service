package com.fundquest.digitalbanking.provider.vas.model.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TransactionEnquiryRequest {

  private String paymentReference;
  private String transactionId;
}

package com.fundquest.digitalbanking.provider.vas.model.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionEnquiryResponse {

  private String billerName;
  private TransactionCustomer customer;
  private VendValueResponse.TokenData tokenData;
  private boolean paid;
  private String kct1;
  private String kct2;
  private String paymentReference;
  private String transactionId;
  private String vendStatus;
  private String narration;
  private String statusCode;
  private BigDecimal amount;
  private String customerMessage;
  private String orderId;
  private String date;
  private String confirmationTime;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class TransactionCustomer {
    private String customerName;
    private String meterNumber;
    private String accountNumber;
    private boolean canVend;
  }
}

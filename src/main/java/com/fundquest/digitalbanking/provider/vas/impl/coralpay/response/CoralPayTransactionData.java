package com.fundquest.digitalbanking.provider.vas.impl.coralpay.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoralPayTransactionData {

  private String billerName;
  private TransactionCustomer customer;
  private CoralPayTokenData tokenData;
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
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class TransactionCustomer {
    private String customerName;
    private String meterNumber;
    private String accountNumber;
    private boolean canVend;
  }
}

package com.fundquest.digitalbanking.provider.vas.impl.coralpay.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoralPayVendData {

  private String packageName;
  private CoralPayTokenData tokenData;
  private boolean paid;
  private String paymentReference;
  private String transactionId;
  private BigDecimal walletBalance;
  private String vendStatus;
  private String narration;
  private String statusCode;
  private BigDecimal amount;
  private BigDecimal convenienceFee;
  private String customerMessage;
}

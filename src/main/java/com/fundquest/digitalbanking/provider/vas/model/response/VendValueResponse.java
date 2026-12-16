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
public class VendValueResponse {

  private String id;
  private String packageName;
  private TokenData tokenData;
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

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class TokenData {
    private StdToken stdToken;
    private String resetToken;
    private String configureToken;
    private String kct1;
    private String kct2;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class StdToken {
    private String amount;
    private String receiptNumber;
    private String tariff;
    private String tax;
    private String units;
    private String unitsType;
    private String value;
  }
}

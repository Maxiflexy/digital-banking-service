package com.fundquest.digitalbanking.vas.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Data;

/** One bill payment for backoffice: the list fields plus token, units, address and the payer. */
@Data
@Builder
public class VasTransactionFeedDetail {

  private String id;
  private String paymentReference;
  private String transactionId;
  private String cbaReference;
  private String userId;
  private String userName;
  private String userPhoneNumber;
  private String billType;
  private String billerName;
  private String packageName;
  private String customerId;
  private String customerName;
  private String customerAddress;
  private String phoneNumber;
  private BigDecimal amount;
  private BigDecimal convenienceFee;
  private String token;
  private String unitsPurchased;
  private String status;
  private String statusCode;
  private String narration;
  private String customerMessage;
  private OffsetDateTime createdAt;
  private OffsetDateTime updatedAt;
}

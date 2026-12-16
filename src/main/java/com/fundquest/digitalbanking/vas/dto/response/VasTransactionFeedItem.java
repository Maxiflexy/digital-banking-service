package com.fundquest.digitalbanking.vas.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VasTransactionFeedItem {

  private String id;
  private String paymentReference;
  private String transactionId;
  private String cbaReference;
  private String userId;
  private String billType;
  private String billerName;
  private String packageName;
  private String customerId;
  private String customerName;
  private String phoneNumber;
  private BigDecimal amount;
  private BigDecimal convenienceFee;
  private String status;
  private String statusCode;
  private String narration;
  private String customerMessage;
  private OffsetDateTime createdAt;
  private OffsetDateTime updatedAt;
}

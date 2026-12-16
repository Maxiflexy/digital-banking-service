package com.fundquest.digitalbanking.vas.dto.response;

import com.fundquest.digitalbanking.vas.enumeration.VasTransactionStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VasTransactionResponse {

  private String id;
  private String paymentReference;
  private String transactionId;
  private String billerGroupSlug;
  private String packageSlug;
  private String packageName;
  private String customerId;
  private String phoneNumber;
  private BigDecimal amount;
  private BigDecimal convenienceFee;
  private VasTransactionStatus status;
  private String statusCode;
  private String customerMessage;
  private OffsetDateTime createdAt;
}

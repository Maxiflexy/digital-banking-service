package com.fundquest.digitalbanking.vas.dto.response;

import com.fundquest.digitalbanking.vas.enumeration.VasTransactionStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VasTransactionDetailResponse {

  private String id;
  private String paymentReference;
  private String transactionId;

  /** Human-readable label e.g. "Airtime Purchase", "Electricity Purchase". */
  private String transactionType;

  private String billerGroupSlug;
  private String billerSlug;
  private String billerName;
  private String packageSlug;
  private String packageName;

  /** Phone number (airtime/data) or meter number (electricity) — the recipient of the vend. */
  private String customerId;

  private String customerName;

  private String customerAddress;

  private String phoneNumber;
  private BigDecimal amount;
  private BigDecimal convenienceFee;
  private VasTransactionStatus status;
  private String statusCode;
  private String narration;
  private String customerMessage;
  private String token;
  private String unitsPurchased;
  private OffsetDateTime createdAt;
}

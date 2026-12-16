package com.fundquest.digitalbanking.provider.vas.impl.coralpay.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CoralPayVendValueRequest {

  private String paymentReference;
  private String customerId;
  private String orderId;
  private Long packageId;
  private String packageSlug;
  private String channel;
  private BigDecimal amount;
  private String customerName;
  private String phoneNumber;
  private String email;
  private String accountNumber;
}

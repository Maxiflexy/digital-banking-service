package com.fundquest.digitalbanking.gateway.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BillPaymentDebitRequest {

  private String accountNumber;
  private BigDecimal amount;
  private String paymentReference;
  private String narration;
  private String billerGroupSlug;
  private String packageSlug;
}

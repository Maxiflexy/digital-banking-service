package com.fundquest.digitalbanking.vas.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class VasPayRequest {

  /** Phone number (airtime/data), meter number (electricity), or betting user ID. */
  @NotBlank(message = "customerId is required")
  private String customerId;

  /** Pass if returned from the customer lookup step (some billers require it). */
  private String orderId;

  /** Either packageSlug or packageId must be provided. */
  private String packageSlug;

  private Long packageId;

  /** Payment channel — defaults to MOBILE if not supplied. */
  private String channel;

  /** Not required for DSTV/GOTV which have fixed package amounts. */
  @NotNull(message = "amount is required") @Positive(message = "amount must be positive") private BigDecimal amount;

  private String customerName;

  private String customerAddress;

  @NotBlank(message = "phoneNumber is required")
  private String phoneNumber;

  private String email;
  private String accountNumber;

  /** The user's own account to debit for this payment. */
  @NotBlank(message = "debitAccountNumber is required")
  private String debitAccountNumber;

  @NotBlank(message = "pinAuthToken is required")
  private String pinAuthToken;
}

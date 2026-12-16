package com.fundquest.digitalbanking.vas.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VasCustomerLookupRequest {

  /** Meter number, betting user ID, smartcard number, etc. */
  @NotBlank(message = "customerId is required")
  private String customerId;

  private String orderId;
  private Long billerId;

  @NotBlank(message = "billerSlug is required")
  private String billerSlug;

  /** Required for Disco billers — the package slug, e.g. IKEDC_PREPAID. */
  private String productName;
}

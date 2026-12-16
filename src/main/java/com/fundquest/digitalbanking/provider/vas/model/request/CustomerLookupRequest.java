package com.fundquest.digitalbanking.provider.vas.model.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CustomerLookupRequest {

  private String customerId;
  private String orderId;
  private Long billerId;
  private String billerSlug;

  /** Required for Disco billers — typically the package slug (e.g. IKEDC_PREPAID). */
  private String productName;
}

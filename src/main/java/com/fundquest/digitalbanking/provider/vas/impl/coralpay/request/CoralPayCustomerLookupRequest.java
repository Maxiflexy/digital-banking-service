package com.fundquest.digitalbanking.provider.vas.impl.coralpay.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CoralPayCustomerLookupRequest {

  private String customerId;
  private String orderId;
  private Long billerId;
  private String billerSlug;
  private String productName;
}

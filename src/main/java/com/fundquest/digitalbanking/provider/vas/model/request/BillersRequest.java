package com.fundquest.digitalbanking.provider.vas.model.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BillersRequest {

  private Long billerGroupId;
  private String billerGroupSlug;
}

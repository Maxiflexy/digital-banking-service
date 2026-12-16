package com.fundquest.digitalbanking.onboarding.dto.external;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BvnLookupRequest {
  private String bvn;
}

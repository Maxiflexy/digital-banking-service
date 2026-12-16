package com.fundquest.digitalbanking.usermanagement.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TierUpgradeVerificationResponse {
  private String message;
  private Boolean bvnVerified;
  private Boolean ninVerified;
}

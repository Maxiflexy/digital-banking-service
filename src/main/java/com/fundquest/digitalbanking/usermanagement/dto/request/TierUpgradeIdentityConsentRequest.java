package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.AssertTrue;
import lombok.Data;

@Data
public class TierUpgradeIdentityConsentRequest {

  private Boolean bvnConsent;

  private Boolean ninConsent;

  @AssertTrue(message = "Only one of bvnConsent or ninConsent can be set at a time")
  public boolean isOnlyOneConsentProvided() {
    return !(Boolean.TRUE.equals(bvnConsent) && Boolean.TRUE.equals(ninConsent));
  }
}

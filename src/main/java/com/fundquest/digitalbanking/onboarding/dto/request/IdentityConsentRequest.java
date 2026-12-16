package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class IdentityConsentRequest {

  @NotBlank(message = "sessionReference is required")
  private String sessionReference;

  private Boolean bvnConsent;

  private Boolean ninConsent;
}

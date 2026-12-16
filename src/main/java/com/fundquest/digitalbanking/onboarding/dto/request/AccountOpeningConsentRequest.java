package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AccountOpeningConsentRequest {

  @NotBlank(message = "sessionReference is required")
  private String sessionReference;
}

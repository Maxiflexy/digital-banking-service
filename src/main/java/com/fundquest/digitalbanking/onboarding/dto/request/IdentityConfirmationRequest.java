package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IdentityConfirmationRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotNull(message = "Confirmation status is required") private Boolean confirmed;
}

package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DashboardAccessRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotNull(message = "Continue onboarding flag is required") private Boolean continueOnboarding;
}

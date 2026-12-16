package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SelfieVerificationRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotBlank(
      message =
          "Selfie image is required") /// todo add custom validation to ensure it begins with /9
  // because we are meant to trucate data:image/jpeg;base64,
  private String selfieBase64;
}

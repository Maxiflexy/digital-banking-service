package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class DeviceVerificationRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotBlank(message = "Verification code is required")
  @Pattern(regexp = "^[0-9]{6}$", message = "Verification code must be 6 digits")
  private String verificationCode;
}

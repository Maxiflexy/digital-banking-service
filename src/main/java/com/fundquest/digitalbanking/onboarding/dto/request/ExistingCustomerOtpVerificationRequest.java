package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ExistingCustomerOtpVerificationRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotBlank(message = "OTP is required")
  private String otp;
}

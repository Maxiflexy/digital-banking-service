package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OtpVerificationRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotBlank(message = "OTP is required")
  @Size(min = 6, max = 6, message = "OTP must be 6 digits")
  @Pattern(regexp = "^[0-9]{6}$", message = "OTP must be numeric")
  private String otp;
}

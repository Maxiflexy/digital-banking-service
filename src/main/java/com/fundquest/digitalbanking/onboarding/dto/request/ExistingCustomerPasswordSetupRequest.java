package com.fundquest.digitalbanking.onboarding.dto.request;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ExistingCustomerPasswordSetupRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotBlank(message = "Password is required")
  @Size(min = PASSWORD_MIN_LENGTH, message = "Password must be at least 8 characters")
  @Pattern(
      regexp = PASSWORD_PATTERN,
      message = "Password must contain uppercase, number, and special character")
  private String password;
}

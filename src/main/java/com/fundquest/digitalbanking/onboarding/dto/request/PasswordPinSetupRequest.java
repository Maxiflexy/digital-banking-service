package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PasswordPinSetupRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotBlank(message = "Password is required")
  @Size(min = 8, message = "Password must be at least 8 characters long")
  @Pattern(
      regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*]).*$",
      message =
          "Password must contain at least one uppercase letter, one digit, and one special character")
  private String password;

  @NotBlank(message = "Transaction PIN is required")
  @Size(min = 4, max = 4, message = "Transaction PIN must be 4 digits")
  @Pattern(regexp = "^[0-9]{4}$", message = "Transaction PIN must be numeric")
  private String transactionPin;
}

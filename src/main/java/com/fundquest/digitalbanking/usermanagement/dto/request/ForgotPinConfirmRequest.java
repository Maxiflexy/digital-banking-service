package com.fundquest.digitalbanking.usermanagement.dto.request;

import static com.fundquest.digitalbanking.common.constant.AppConstants.PIN_PATTERN;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ForgotPinConfirmRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotBlank
  @Pattern(regexp = PIN_PATTERN, message = "Transaction PIN must be a 4-digit number")
  private String newPin;

  @NotBlank(message = "Confirm PIN is required")
  private String confirmPin;
}

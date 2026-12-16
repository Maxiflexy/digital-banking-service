package com.fundquest.digitalbanking.onboarding.dto.request;

import static com.fundquest.digitalbanking.common.constant.AppConstants.PIN_PATTERN;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ExistingCustomerTransactionPinSetupRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotBlank(message = "Transaction PIN is required")
  @Pattern(regexp = PIN_PATTERN, message = "Transaction PIN must be exactly 4 digits")
  private String transactionPin;
}

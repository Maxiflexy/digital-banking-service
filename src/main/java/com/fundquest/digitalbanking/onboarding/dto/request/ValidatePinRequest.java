package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ValidatePinRequest {

  @Pattern(regexp = "^[0-9]{4}$", message = "Transaction PIN must be 4 digits")
  private String transactionPin;

  private String biometricToken;
}

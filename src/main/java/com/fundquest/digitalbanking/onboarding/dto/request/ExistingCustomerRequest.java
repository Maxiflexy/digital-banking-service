package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ExistingCustomerRequest {

  @NotBlank(message = "Account number (10 digit NUBAN) is required")
  @Pattern(regexp = "^[0-9]{10}$", message = "Account number must be 10 digits")
  private String accountNumber;
}

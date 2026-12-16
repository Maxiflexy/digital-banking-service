package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResendExistingCustomerOtpRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;
}

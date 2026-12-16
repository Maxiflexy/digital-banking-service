package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForgotPinResendOtpRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;
}

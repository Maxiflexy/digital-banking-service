package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResendChangeEmailOtpRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;
}

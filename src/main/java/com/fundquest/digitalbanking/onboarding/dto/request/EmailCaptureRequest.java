package com.fundquest.digitalbanking.onboarding.dto.request;

import com.fundquest.digitalbanking.common.validation.ValidEmail;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmailCaptureRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotBlank(message = "Email address is required")
  @ValidEmail
  private String email;
}

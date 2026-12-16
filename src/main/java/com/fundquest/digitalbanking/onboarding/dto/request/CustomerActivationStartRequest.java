package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CustomerActivationStartRequest {

  @NotBlank(message = "Email is required")
  @Email(message = "Email is invalid")
  private String email;
}

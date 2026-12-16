package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InitiateChangeEmailRequest {

  @NotBlank(message = "Email address is required")
  @Email(message = "Invalid email address format")
  private String newEmail;
}

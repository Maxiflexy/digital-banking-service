package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InitiateChangePhoneRequest {

  @NotBlank(message = "Phone number is required")
  private String newPhoneNumber;
}

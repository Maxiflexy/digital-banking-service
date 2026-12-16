package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class PhoneNumberRequest {

  @NotBlank(message = "Phone number is required")
  @Pattern(regexp = "^\\+?234[0-9]{10}$", message = "Invalid Nigerian phone number format")
  private String phoneNumber;
}

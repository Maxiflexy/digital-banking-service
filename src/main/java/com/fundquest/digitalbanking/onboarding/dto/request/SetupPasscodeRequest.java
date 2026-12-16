package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class SetupPasscodeRequest {

  @NotBlank(message = "Passcode is required")
  @Pattern(regexp = "\\d{6}", message = "Passcode must be exactly 6 digits")
  private String passcode;
}

package com.fundquest.digitalbanking.onboarding.dto.request;

import com.fundquest.digitalbanking.models.enumeration.IdentityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class IdentityVerificationRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotNull(message = "Identity type is required") private IdentityType identityType;

  @NotBlank(message = "Identity number is required")
  @Size(min = 11, max = 11, message = "Identity number must be 11 digits")
  @Pattern(regexp = "^[0-9]{11}$", message = "Identity number must be numeric")
  private String identityNumber;
}

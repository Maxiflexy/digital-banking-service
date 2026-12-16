package com.fundquest.digitalbanking.onboarding.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BvnVerificationRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotBlank(message = "BVN is required")
  @Size(min = 11, max = 11, message = "BVN must be 11 digits")
  @Pattern(regexp = "^[0-9]{11}$", message = "BVN must be numeric")
  private String bvn;
}

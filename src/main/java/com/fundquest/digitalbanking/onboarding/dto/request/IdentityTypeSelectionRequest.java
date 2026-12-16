package com.fundquest.digitalbanking.onboarding.dto.request;

import com.fundquest.digitalbanking.models.enumeration.IdentityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IdentityTypeSelectionRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotNull(message = "Identity type is required - NIN, BVN") private IdentityType identityType;
}

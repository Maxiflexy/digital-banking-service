package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IdentityTypeSelectionResponse {
  private String sessionReference;
  private String identityType;
  private String message;
  private String nextStep;
}

package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AccountPurposeResponse {
  private String sessionReference;
  private String message;
  private String nextStep;
}

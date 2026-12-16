package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResumeOnboardingResponse {
  private String sessionReference;
  private String resumeStep;
  private String message;
}

package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PasswordSetupResponse {
  private String sessionReference;
  private String message;
  private String nextStep;
  private Boolean canAccessDashboard;
}

package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardAccessResponse {
  private String sessionReference;
  private String userId;
  private String phoneNumber;
  private String message;
  private String accessToken;
  private String tokenType;
  private Boolean onboardingComplete;
}

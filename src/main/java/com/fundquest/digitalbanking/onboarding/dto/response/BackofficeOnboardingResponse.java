package com.fundquest.digitalbanking.onboarding.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BackofficeOnboardingResponse {

  private String sessionReference;
  private String maskedEmail;
  private String maskedPhoneNumber;
  private String nextStep;
  private Boolean onboardingComplete;
  private String accessToken;
  private String tokenType;
  private Long expiresIn;
  private String refreshToken;
  private Long refreshTokenExpiresIn;
}

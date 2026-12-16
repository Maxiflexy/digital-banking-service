package com.fundquest.digitalbanking.onboarding.dto.response;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OnboardingIdentityVerificationResponse {
  private String sessionReference;
  private String identityType;
  private String firstName;
  private String middleName;
  private String lastName;
  private LocalDate dateOfBirth;
  private String gender;
  private String identityNumber;
  private String message;
  private String nextStep;
}

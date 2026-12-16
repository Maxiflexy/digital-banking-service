package com.fundquest.digitalbanking.onboarding.dto.response;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {

  private String userId;
  private String firstName;
  private String lastName;
  private String phoneNumber;
  private LocalDate dateOfBirth;
  private AccountDetails accountDetails;
  private String accessToken;
  private String tokenType;
  private Long expiresIn;
  private String refreshToken;
  private Long refreshTokenExpiresIn;
  private Boolean requiresDeviceVerification;
  private String sessionReference;
  private Boolean onboardingComplete;
  // Set only while a backoffice-provisioned customer still has first-login steps left
  private String nextStep;

  @Data
  @Builder
  public static class AccountDetails {
    private String accountId;
    private String accountNumber;
    private String accountName;
    private String tier;
  }
}

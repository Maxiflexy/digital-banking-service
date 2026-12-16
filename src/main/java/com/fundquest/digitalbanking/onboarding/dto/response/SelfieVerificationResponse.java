package com.fundquest.digitalbanking.onboarding.dto.response;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
public class SelfieVerificationResponse {
  private String sessionReference;
  private String message;
  private Boolean verified;
  private String nextStep;
  private String accessToken;
  private String tokenType;

  private String userId;
  private String firstName;
  private String lastName;
  private String middleName;
  private String phoneNumber;
  private LocalDate dateOfBirth;
  private AccountDetails accountDetails;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class AccountDetails {
    private String accountId;
    private String accountNumber;
    private String accountName;
    private String tier;
    private String bankName;
  }
}

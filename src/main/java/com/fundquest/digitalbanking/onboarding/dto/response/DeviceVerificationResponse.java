package com.fundquest.digitalbanking.onboarding.dto.response;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceVerificationResponse {

  private String message;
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

  @Data
  @Builder
  public static class AccountDetails {
    private String accountId;
    private String accountNumber;
    private String accountName;
    private String tier;
  }
}

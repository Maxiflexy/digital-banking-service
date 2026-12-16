package com.fundquest.digitalbanking.identityverification.dto.response;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
public class IdentityVerificationResponse {
  private Boolean success;
  private String message;
  private String provider;
  private VerificationData data;

  @Data
  @Builder
  public static class VerificationData {
    private String verificationStatus;
    private BvnDetails bvnData;
    private NinDetails ninData;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class BvnDetails {
    private String bvn;
    private String firstName;
    private String middleName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String gender;
    private String phoneNumber;
    private String nationality;
    private String stateOfOrigin;
    private String lgaOfOrigin;
    private String nin;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class NinDetails {
    private String nin;
    private String firstName;
    private String middleName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String gender;
    private String phoneNumber;
    private String nationality;
    private String stateOfOrigin;
    private String lgaOfOrigin;
  }
}

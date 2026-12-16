package com.fundquest.digitalbanking.onboarding.dto.external;

import java.time.LocalDate;
import lombok.Data;

@Data
public class BvnLookupResponse {
  private Boolean success;
  private BvnData data;
  private String message;
  private String provider;
  private String timestamp;

  @Data
  public static class BvnData {
    private BvnDetails bvnData;
    private String verificationStatus;
  }

  @Data
  public static class BvnDetails {
    private String bvn;
    private String firstName;
    private String lastName;
    private String middleName;
    private String fullName;
    private String gender;
    private LocalDate dateOfBirth;
    private String phoneNumber1;
    private String phoneNumber2;
    private String email;
    private String nationality;
    private String stateOfOrigin;
    private String stateOfResidence;
    private String lgaOfOrigin;
    private String lgaOfResidence;
    private String maritalStatus;
    private String residentialAddress;
    private String enrollmentBank;
    private String enrollmentBranch;
    private String nin;
    private String imageBase64;
    private String watchListed;
    private String title;
    private String levelOfAccount;
  }
}

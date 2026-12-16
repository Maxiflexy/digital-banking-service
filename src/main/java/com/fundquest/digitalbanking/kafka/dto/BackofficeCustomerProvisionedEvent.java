package com.fundquest.digitalbanking.kafka.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BackofficeCustomerProvisionedEvent {

  private String customerPublicId;
  private Integer cbaCustomerId;
  private String cbaCustomerCode;
  private String firstName;
  private String middleName;
  private String lastName;
  private String phoneNumber;
  private String email;
  private String bvn;
  private String nin;
  private LocalDate dateOfBirth;
  private String gender;
  private String nationality;
  private String stateOfOrigin;
  private String lgaOfOrigin;
  private String password;
  private Boolean politicallyExposed;
  // Null when backoffice has none on file
  private Address address;
  private NextOfKin nextOfKin;
  private IdentityDocument identityDocument;

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Address {
    private String address;
    private String city;
    private String state;
    private String lga;
    private String country;
    private String zipCode;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class NextOfKin {
    private String fullName;
    private String phoneNumber;
    private String email;
    private String gender;
    private LocalDate dateOfBirth;
    // SIBLING, PARENT, SPOUSE or RELATIVE; null when backoffice couldn't map the staff text
    private String relationship;
    private String relationshipDescription;
    private String address;
    private String city;
    private String state;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class IdentityDocument {
    // NATIONAL_ID, INTERNATIONAL_PASSPORT, VOTERS_CARD or DRIVERS_LICENSE
    private String type;
    private String identityNumber;
    private LocalDate issuanceDate;
    private LocalDate expiryDate;
    private String fileName;
    private String fileUrl;
  }
}

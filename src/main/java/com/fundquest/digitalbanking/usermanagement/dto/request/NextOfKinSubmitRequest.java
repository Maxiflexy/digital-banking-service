package com.fundquest.digitalbanking.usermanagement.dto.request;

import static com.fundquest.digitalbanking.common.constant.AppConstants.PHONE_NUMBER_REGEX;

import com.fundquest.digitalbanking.common.validation.ValidEmail;
import com.fundquest.digitalbanking.models.enumeration.Gender;
import com.fundquest.digitalbanking.models.enumeration.NextOfKinRelationship;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class NextOfKinSubmitRequest {

  @NotBlank(message = "Full name is required")
  private String fullName;

  @NotBlank(message = "Phone number is required")
  @Pattern(regexp = PHONE_NUMBER_REGEX, message = "Invalid phone number format")
  private String phoneNumber;

  @NotNull(message = "Relationship is required: SIBLING | PARENT | SPOUSE | RELATIVE") private NextOfKinRelationship relationship;

  @NotNull(message = "Gender is required: MALE | FEMALE") private Gender gender;

  @NotBlank(message = "Date of birth is required")
  @Pattern(
      regexp = "^\\d{4}-\\d{2}-\\d{2}$",
      message = "Date of birth must be in YYYY-MM-DD format")
  private String dateOfBirth;

  @NotBlank(message = "Address is required")
  private String address;

  @NotBlank(message = "State is required")
  private String state;

  @NotBlank(message = "LGA is required")
  private String lga;

  private String landmark;

  @ValidEmail private String email;
}

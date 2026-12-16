package com.fundquest.digitalbanking.onboarding.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fundquest.digitalbanking.common.validation.ValidEmail;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InitiatePasswordRecoveryRequest {

  @Pattern(regexp = "^\\+?234[0-9]{10}$", message = "Invalid Nigerian phone number format")
  private String phoneNumber;

  @ValidEmail private String email;

  @JsonIgnore
  @AssertTrue(message = "Provide either phoneNumber or email, not both")
  public boolean isValidIdentifier() {
    boolean hasPhone = phoneNumber != null && !phoneNumber.isBlank();
    boolean hasEmail = email != null && !email.isBlank();
    return hasPhone ^ hasEmail;
  }
}

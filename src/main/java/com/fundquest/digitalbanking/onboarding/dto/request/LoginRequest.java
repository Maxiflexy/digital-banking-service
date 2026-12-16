package com.fundquest.digitalbanking.onboarding.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fundquest.digitalbanking.util.LoginIdentifierUtil;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class LoginRequest {

  @NotBlank(message = "Identifier is required")
  private String identifier;

  private String password;

  @Pattern(regexp = "\\d{6}", message = "Passcode must be exactly 6 digits")
  private String passcode;

  @JsonIgnore
  @AssertTrue(message = "Provide either password or passcode, not both")
  public boolean isValidCredential() {
    boolean hasPassword = password != null && !password.isBlank();
    boolean hasPasscode = passcode != null && !passcode.isBlank();
    return hasPassword ^ hasPasscode;
  }

  @JsonIgnore
  @AssertTrue(message = "Invalid identifier format")
  public boolean isValidIdentifier() {
    if (identifier == null || identifier.isBlank()) return true;
    return LoginIdentifierUtil.validate(identifier.trim()) == null;
  }
}

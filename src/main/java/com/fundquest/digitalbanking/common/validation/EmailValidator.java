package com.fundquest.digitalbanking.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class EmailValidator implements ConstraintValidator<ValidEmail, String> {

  /**
   * Requires a local part, @, a domain with at least one dot, and a TLD of at least 2 characters.
   * Rejects single-char TLDs and bare hostnames (e.g. "user@test.t" or "user@localhost").
   */
  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null || value.isBlank()) {
      return true; // @NotBlank handles null/blank separately
    }
    return EMAIL_PATTERN.matcher(value.trim()).matches();
  }
}

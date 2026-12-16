package com.fundquest.digitalbanking.usermanagement.dto.request;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ConfirmChangePasswordRequest {

  @NotBlank private String sessionReference;

  @NotBlank
  @Size(min = PASSWORD_MIN_LENGTH, message = "Password must be at least 8 characters long")
  @Pattern(
      regexp = PASSWORD_PATTERN,
      message =
          "Password must contain at least one uppercase letter, one number, and one special character")
  private String newPassword;

  @NotBlank private String confirmPassword;
}

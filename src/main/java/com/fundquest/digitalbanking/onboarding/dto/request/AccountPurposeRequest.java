package com.fundquest.digitalbanking.onboarding.dto.request;

import com.fundquest.digitalbanking.models.enumeration.AccountPurpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AccountPurposeRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotNull(message = "Account purpose is required") private AccountPurpose purpose;

  @Size(max = 255, message = "Description must not exceed 255 characters")
  private String otherDescription;
}

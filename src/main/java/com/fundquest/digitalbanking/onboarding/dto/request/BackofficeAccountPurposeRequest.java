package com.fundquest.digitalbanking.onboarding.dto.request;

import com.fundquest.digitalbanking.models.enumeration.AccountPurpose;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BackofficeAccountPurposeRequest {

  @NotNull(message = "Account purpose is required") private AccountPurpose purpose;

  @Size(max = 255)
  private String otherDescription;
}

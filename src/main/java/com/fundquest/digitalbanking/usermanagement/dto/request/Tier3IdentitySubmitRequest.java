package com.fundquest.digitalbanking.usermanagement.dto.request;

import com.fundquest.digitalbanking.models.enumeration.IdentityDocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class Tier3IdentitySubmitRequest {

  @NotNull(message = "Politician status is required") private Boolean isPolitician;

  @NotNull(message = "Identity document type is required") private IdentityDocumentType identityType;

  @NotBlank(message = "Identity number is required")
  private String identityNumber;

  private LocalDate dateOfIssuance;

  private LocalDate dateOfExpiry;
}

package com.fundquest.digitalbanking.usermanagement.dto.request;

import com.fundquest.digitalbanking.models.enumeration.AddressDocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplyAddressChangeRequest {
  @NotBlank private String state;
  @NotBlank private String lga;
  @NotBlank private String address;
  private String landmark;
  @NotNull private AddressDocumentType documentType;
  @NotBlank private String documentUrl;
  private String documentFileName;
}

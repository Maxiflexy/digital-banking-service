package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddressSubmissionRequest {

  @NotBlank(message = "State is required")
  private String state;

  @NotBlank(message = "LGA is required")
  private String lga;

  @NotBlank(message = "Address is required")
  private String address;

  private String landmark;
}

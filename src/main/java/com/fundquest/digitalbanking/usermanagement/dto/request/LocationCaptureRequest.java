package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LocationCaptureRequest {

  @NotBlank(message = "Latitude is required")
  private String latitude;

  @NotBlank(message = "Longitude is required")
  private String longitude;
}

package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReverseGeocodeRequest {

  @NotBlank(message = "Latitude is required")
  private String lat;

  @NotBlank(message = "Longitude is required")
  private String lng;
}

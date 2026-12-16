package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LogoutDeviceRequest {

  @NotBlank(message = "Pin auth token is required")
  private String pinAuthToken;
}

package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ValidatePinResponse {

  private String pinAuthToken;
  private long expiresIn;
}

package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InitiatePasswordRecoveryResponse {

  private String sessionReference;
  private String message;
  private String maskedPhoneNumber;
}

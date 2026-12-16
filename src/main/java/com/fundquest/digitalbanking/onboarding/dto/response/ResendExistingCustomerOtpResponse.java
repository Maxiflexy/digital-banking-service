package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResendExistingCustomerOtpResponse {

  private String sessionReference;
  private String maskedPhoneNumber;
  private String message;
}

package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResendOtpResponse {
  private String sessionReference;
  private String message;
  private String deliveryMethod;
  private String maskedPhoneNumber;
}

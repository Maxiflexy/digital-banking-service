package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExistingCustomerResponse {

  private String sessionReference;
  private String firstName;
  private String lastName;
  private String maskedPhoneNumber;
  private String accountStatus;
  private String message;
  private String nextStep;
}

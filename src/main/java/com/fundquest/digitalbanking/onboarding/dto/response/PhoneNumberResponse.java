package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PhoneNumberResponse {
  private String sessionReference;
  private String message;
  private Boolean userAlreadyExists;
  private String resumeStep;
  private Boolean cbaCustomerExists;
  private String redirectTo;
}

package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SetupPasscodeResponse {

  private String message;
  private Boolean passcodeEnabled;
}

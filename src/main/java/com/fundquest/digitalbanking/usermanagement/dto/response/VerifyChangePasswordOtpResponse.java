package com.fundquest.digitalbanking.usermanagement.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VerifyChangePasswordOtpResponse {

  private String sessionReference;
  private boolean otpVerified;
}

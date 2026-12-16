package com.fundquest.digitalbanking.usermanagement.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InitiateChangePasswordResponse {

  private String sessionReference;
  private String maskedPhoneNumber;
}

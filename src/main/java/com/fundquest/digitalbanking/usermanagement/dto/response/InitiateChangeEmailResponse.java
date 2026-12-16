package com.fundquest.digitalbanking.usermanagement.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InitiateChangeEmailResponse {

  private String sessionReference;
  private String maskedEmail;
}

package com.fundquest.digitalbanking.onboarding.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExistingCustomerAccountCreationResponse {

  private String userId;
  private String firstName;
  private String lastName;
  private String accountNumber;
  private String accountName;
  private String tier;
  private String accessToken;
  private String tokenType;
  private String message;
}

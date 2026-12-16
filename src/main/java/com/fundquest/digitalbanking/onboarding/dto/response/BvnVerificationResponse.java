package com.fundquest.digitalbanking.onboarding.dto.response;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BvnVerificationResponse {
  private String sessionReference;
  private String firstName;
  private String lastName;
  private LocalDate dateOfBirth;
  private String gender;
  private String message;
}

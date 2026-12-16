package com.fundquest.digitalbanking.kafka.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AccountOpeningConsentRecordedEvent {

  private String userId;
  private String fullName;
  private String consentText;
}

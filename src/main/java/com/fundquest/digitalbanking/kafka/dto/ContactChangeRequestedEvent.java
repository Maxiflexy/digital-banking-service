package com.fundquest.digitalbanking.kafka.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Published when a customer has completed OTP + PIN verification for a phone/email change.
 * Backoffice reviews it via maker-checker and, once approved, calls the internal endpoint to apply
 * the change.
 */
@Data
@Builder
public class ContactChangeRequestedEvent {
  private String requestId;
  private String userId;

  /** PHONE or EMAIL */
  private String changeType;

  private String currentValue;
  private String newValue;
  private String requestedAt;
}

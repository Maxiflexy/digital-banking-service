package com.fundquest.digitalbanking.kafka.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Published when a customer asks to change their address (separate from tier upgrade). Backoffice
 * reviews it via maker-checker and, once approved, calls the internal endpoint to apply it.
 */
@Data
@Builder
public class AddressChangeRequestedEvent {
  private String requestId;
  private String userId;

  private String currentState;
  private String currentLga;
  private String currentAddress;
  private String currentLandmark;

  private String newState;
  private String newLga;
  private String newAddress;
  private String newLandmark;

  private String documentType;
  private String documentUrl;
  private String documentFileName;
  private String requestedAt;
}

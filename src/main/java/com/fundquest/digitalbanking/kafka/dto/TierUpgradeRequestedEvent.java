package com.fundquest.digitalbanking.kafka.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TierUpgradeRequestedEvent {
  private String userId;
  private String accountNumber;
  private String currentTier;
  private String targetTier;
  private String addressDocumentType;
  private String addressDocumentUrl;
  private String identityDocumentType;
  private String identityDocumentUrl;
  private String state;
  private String lga;
  private String address;
  private String landmark;
}

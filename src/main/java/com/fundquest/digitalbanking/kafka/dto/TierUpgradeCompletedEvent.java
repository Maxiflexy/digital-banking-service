package com.fundquest.digitalbanking.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TierUpgradeCompletedEvent {
  private String userId;
  private String accountNumber;
  private String newTier;
  private boolean approved;
  private String note;
}

package com.fundquest.digitalbanking.kafka.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccountProtectionUpdateCompletedEvent {
  private String userId;
  private String accountNumber;
  private boolean success;
  private boolean accountProtection;
  private String note;
  private String completedAt;
}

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
public class AccountClosureCompletedEvent {
  private String userId;
  private String accountNumber;
  private boolean approved;
  private String note;
  private String approverId;
  private String completedAt;
}

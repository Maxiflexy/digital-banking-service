package com.fundquest.digitalbanking.account.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GoalVestProtectionUpdateResponse {
  private String accountNumber;
  private String accountName;
  private boolean accountProtection;
  private String protectionStartDate;
  private String protectionEndDate;
  private String reason;
  private String requestedAt;
}

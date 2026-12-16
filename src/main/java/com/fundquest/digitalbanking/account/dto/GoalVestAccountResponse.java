package com.fundquest.digitalbanking.account.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GoalVestAccountResponse {
  private String accountName;
  private String accountType;
  private String purpose;
  private boolean accountProtection;
  private String protectionStartDate;
  private String protectionEndDate;
}

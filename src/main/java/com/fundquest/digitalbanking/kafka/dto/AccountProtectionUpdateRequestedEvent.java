package com.fundquest.digitalbanking.kafka.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AccountProtectionUpdateRequestedEvent {
  private String userId;
  private String cbaCustomerCode;
  private String accountId;
  private String accountNumber;
  private String accountName;
  private boolean accountProtection;
  private String protectionStartDate;
  private String protectionEndDate;
  private String reason;
  private String requestedAt;
}

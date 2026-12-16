package com.fundquest.digitalbanking.kafka.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AccountClosureRequestedEvent {
  private String userId;
  private String cbaCustomerCode;
  private String accountId;
  private String accountNumber;
  private String accountName;
  private String accountType;
  private String requestedAt;
}

package com.fundquest.digitalbanking.kafka.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QuestPayAccountRequestedEvent {
  private String userId;
  private Integer cbaCustomerId;
  private String cbaCustomerCode;
  private String firstName;
  private String lastName;
  private String middleName;
  private String phoneNumber;
  private String accountType;
  private String tier;
}

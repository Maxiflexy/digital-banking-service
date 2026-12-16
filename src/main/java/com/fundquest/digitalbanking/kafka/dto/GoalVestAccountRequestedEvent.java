package com.fundquest.digitalbanking.kafka.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Published on ACCOUNT_CREATION_REQUESTED when an existing user asks for an additional GOAL_VEST
 * account. Kept separate from {@link AccountCreationRequestedEvent} (onboarding) so changes here do
 * not affect that flow.
 */
@Data
@Builder
public class GoalVestAccountRequestedEvent {
  private String userId;
  private Integer cbaCustomerId;
  private String cbaCustomerCode;
  private String firstName;
  private String lastName;
  private String middleName;
  private String phoneNumber;
  private String accountType;
  private String tier;
  private String accountName;
  private String accountPurpose;
  private boolean accountProtection;
  private String protectionStartDate;
  private String protectionEndDate;
}

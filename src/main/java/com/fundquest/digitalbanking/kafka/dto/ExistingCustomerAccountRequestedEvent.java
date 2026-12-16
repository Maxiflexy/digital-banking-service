package com.fundquest.digitalbanking.kafka.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExistingCustomerAccountRequestedEvent {
  private String userId;
  private String accountNumber;
  private String firstName;
  private String lastName;
  private String phoneNumber;
  private String clientType;
  private String deviceType;
  private String deviceName;
  private String osName;
  private String osVersion;
}

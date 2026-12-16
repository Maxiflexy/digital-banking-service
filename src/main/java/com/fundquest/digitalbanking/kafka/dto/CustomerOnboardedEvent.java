package com.fundquest.digitalbanking.kafka.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CustomerOnboardedEvent {
  private String userId;
  private String customerName;
  private String email;
  private String accountNumber;
  private String phoneNumber;
  private String tierLevel;
  private OffsetDateTime dateOnboarded;
  private String status;
  private String clientType;
  private String deviceType;
  private String deviceName;
  private String osName;
  private String osVersion;
  private String bvn;
  private String nin;
  private String gender;
  private LocalDate dateOfBirth;
  private String verificationMethod;
  private Integer cbaCustomerId;
  private String cbaCustomerCode;
}

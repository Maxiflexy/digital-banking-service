package com.fundquest.digitalbanking.kafka.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Published by backoffice once a phone/email/address change request has been reviewed. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContactChangeCompletedEvent {
  private String requestId;
  private String userId;

  /** PHONE, EMAIL or ADDRESS */
  private String changeType;

  private boolean approved;
  private String note;
  private String approverId;
  private String completedAt;
}

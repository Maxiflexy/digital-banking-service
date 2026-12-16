package com.fundquest.digitalbanking.kafka.dto;

import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CustomerLoginEvent {
  private String userId;
  private String eventType; // LOGIN | LOGOUT
  private String deviceId; // null on LOGOUT — only one active login is tracked per user
  private String deviceName;
  private String osName;
  private String osVersion;
  private String ipAddress;
  private OffsetDateTime occurredAt;
}

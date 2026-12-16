package com.fundquest.digitalbanking.usermanagement.dto.response;

import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeviceSessionResponse {

  private String deviceId;
  private String deviceName;
  private String deviceType;
  private String osName;
  private String osVersion;
  private String browserName;
  private String lastUsedIpAddress;
  private OffsetDateTime lastUsedAt;
  private boolean isCurrent;
}

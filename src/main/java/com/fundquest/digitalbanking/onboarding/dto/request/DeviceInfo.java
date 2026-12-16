package com.fundquest.digitalbanking.onboarding.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceInfo {

  private String clientType;
  private String deviceId;
  private String deviceName;
  private String deviceType;
  private String osName;
  private String osVersion;
  private String browserName;
  private String browserVersion;
  private String userAgent;
  private String ipAddress;
}

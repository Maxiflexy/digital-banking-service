package com.fundquest.digitalbanking.usermanagement.dto.response;

import java.time.OffsetDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ManageDevicesResponse {

  private CurrentDeviceInfo currentDevice;
  private List<OtherDeviceInfo> otherDevices;

  @Data
  @Builder
  public static class CurrentDeviceInfo {
    private String deviceId;
    private String deviceName;
    private String deviceType;
    private String osName;
    private String osVersion;
    private String lastUsedIpAddress;
    private OffsetDateTime lastUsedAt;
    private List<LoginHistoryEntry> loginHistory;
  }

  @Data
  @Builder
  public static class OtherDeviceInfo {
    private String deviceId;
    private String deviceName;
    private String deviceType;
    private String osName;
    private String osVersion;
    private String lastUsedIpAddress;
    private OffsetDateTime lastUsedAt;
    private String status;
  }

  @Data
  @Builder
  public static class LoginHistoryEntry {
    private String ipAddress;
    private OffsetDateTime loginAt;
  }
}

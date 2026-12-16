package com.fundquest.digitalbanking.util;

import com.fundquest.digitalbanking.onboarding.dto.request.DeviceInfo;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UtilityClass
public class DeviceHelper {

  private static final String HASH_ALGORITHM = "SHA-256";

  public static String generateDeviceFingerprint(DeviceInfo deviceInfo) {
    // Prefer stable device UUID supplied by the mobile app (persisted in Keychain/Keystore).
    // This survives OS updates and app updates, making it the most reliable identifier.
    if (deviceInfo.getDeviceId() != null && !deviceInfo.getDeviceId().isBlank()) {
      return hashString(deviceInfo.getDeviceId().trim().toLowerCase());
    }

    // Fallback: derive fingerprint from stable, non-volatile fields only.
    // Deliberately excludes osVersion and userAgent which change on routine OS/app updates.
    String rawFingerprint =
        String.format(
            "%s|%s|%s",
            deviceInfo.getDeviceType(),
            deviceInfo.getOsName(),
            deviceInfo.getBrowserName() != null ? deviceInfo.getBrowserName() : "");

    return hashString(rawFingerprint);
  }

  private static String hashString(String input) {
    try {
      MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
      byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
      return bytesToHex(hash);
    } catch (NoSuchAlgorithmException e) {
      log.error("Error generating device fingerprint", e);
      throw new RuntimeException("Error generating device fingerprint", e);
    }
  }

  private static String bytesToHex(byte[] bytes) {
    StringBuilder result = new StringBuilder();
    for (byte b : bytes) {
      result.append(String.format("%02x", b));
    }
    return result.toString();
  }

  public static String generateDeviceName(DeviceInfo deviceInfo) {
    if (deviceInfo.getDeviceName() != null && !deviceInfo.getDeviceName().trim().isEmpty()) {
      return deviceInfo.getDeviceName();
    }

    String osInfo =
        deviceInfo.getOsVersion() != null
            ? String.format("%s %s", deviceInfo.getOsName(), deviceInfo.getOsVersion())
            : deviceInfo.getOsName();

    String browserInfo =
        deviceInfo.getBrowserName() != null
            ? String.format(" - %s", deviceInfo.getBrowserName())
            : "";

    return String.format("%s (%s%s)", deviceInfo.getDeviceType(), osInfo, browserInfo);
  }
}

package com.fundquest.digitalbanking.util;

import com.fundquest.digitalbanking.onboarding.dto.request.DeviceInfo;
import jakarta.servlet.http.HttpServletRequest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UtilityClass
public class DeviceInfoExtractor {

  public static DeviceInfo extractDeviceInfo(HttpServletRequest request) {
    String userAgent = request.getHeader("User-Agent");
    String ipAddress = extractIpAddress(request);

    String clientType = normalizeClientType(request.getHeader("X-Client-Type"));
    String customDeviceId = request.getHeader("X-Device-ID");
    String customDeviceName = request.getHeader("X-Device-Name");
    String customDeviceType = request.getHeader("X-Device-Type");
    String customOsName = request.getHeader("X-OS-Name");
    String customOsVersion = request.getHeader("X-OS-Version");
    String customAppVersion = request.getHeader("X-App-Version");

    if (customDeviceType != null && customOsName != null) {
      return DeviceInfo.builder()
          .clientType(clientType)
          .deviceId(customDeviceId)
          .deviceName(customDeviceName != null ? customDeviceName : "Unknown Device")
          .deviceType(normalizeDeviceType(customDeviceType))
          .osName(customOsName)
          .osVersion(customOsVersion)
          .browserName(customAppVersion != null ? "FundQuest App" : null)
          .browserVersion(customAppVersion)
          .userAgent(userAgent != null ? userAgent : "Unknown")
          .ipAddress(ipAddress)
          .build();
    }

    DeviceInfo parsed = parseUserAgent(userAgent, ipAddress);
    parsed.setClientType(clientType);
    return parsed;
  }

  private static DeviceInfo parseUserAgent(String userAgent, String ipAddress) {
    if (userAgent == null || userAgent.isEmpty()) {
      return createDefaultDeviceInfo(ipAddress);
    }

    String deviceType = detectDeviceType(userAgent);
    String osName = detectOsName(userAgent);
    String osVersion = detectOsVersion(userAgent, osName);
    String browserName = detectBrowserName(userAgent);
    String browserVersion = detectBrowserVersion(userAgent, browserName);
    String deviceName = generateDeviceName(deviceType, osName, osVersion, browserName);

    return DeviceInfo.builder()
        .deviceName(deviceName)
        .deviceType(deviceType)
        .osName(osName)
        .osVersion(osVersion)
        .browserName(browserName)
        .browserVersion(browserVersion)
        .userAgent(userAgent)
        .ipAddress(ipAddress)
        .build();
  }

  private static String detectDeviceType(String userAgent) {
    String lowerUA = userAgent.toLowerCase();

    if (lowerUA.contains("mobile") || lowerUA.contains("android") || lowerUA.contains("iphone")) {
      return "MOBILE";
    }

    if (lowerUA.contains("tablet") || lowerUA.contains("ipad")) {
      return "TABLET";
    }

    if (lowerUA.contains("windows") || lowerUA.contains("macintosh") || lowerUA.contains("linux")) {
      return "DESKTOP";
    }

    if (lowerUA.contains("postman")) {
      return "WEB";
    }

    return "WEB";
  }

  private static String detectOsName(String userAgent) {
    String lowerUA = userAgent.toLowerCase();

    if (lowerUA.contains("windows nt 10")) return "Windows";
    if (lowerUA.contains("windows nt 6.3")) return "Windows";
    if (lowerUA.contains("windows nt 6.2")) return "Windows";
    if (lowerUA.contains("windows nt 6.1")) return "Windows";
    if (lowerUA.contains("windows")) return "Windows";

    if (lowerUA.contains("mac os x") || lowerUA.contains("macintosh")) return "macOS";

    if (lowerUA.contains("iphone") || lowerUA.contains("ipad")) return "iOS";

    if (lowerUA.contains("android")) return "Android";

    if (lowerUA.contains("linux")) return "Linux";

    if (lowerUA.contains("postman")) return "Postman Runtime";

    return "Unknown";
  }

  private static String detectOsVersion(String userAgent, String osName) {
    try {
      switch (osName) {
        case "Windows":
          if (userAgent.contains("Windows NT 10.0")) return "10";
          if (userAgent.contains("Windows NT 6.3")) return "8.1";
          if (userAgent.contains("Windows NT 6.2")) return "8";
          if (userAgent.contains("Windows NT 6.1")) return "7";
          break;

        case "macOS":
          Pattern macPattern = Pattern.compile("Mac OS X ([0-9._]+)");
          Matcher macMatcher = macPattern.matcher(userAgent);
          if (macMatcher.find()) {
            return macMatcher.group(1).replace("_", ".");
          }
          break;

        case "iOS":
          Pattern iosPattern = Pattern.compile("OS ([0-9_]+)");
          Matcher iosMatcher = iosPattern.matcher(userAgent);
          if (iosMatcher.find()) {
            return iosMatcher.group(1).replace("_", ".");
          }
          break;

        case "Android":
          Pattern androidPattern = Pattern.compile("Android ([0-9.]+)");
          Matcher androidMatcher = androidPattern.matcher(userAgent);
          if (androidMatcher.find()) {
            return androidMatcher.group(1);
          }
          break;
      }
    } catch (Exception e) {
      log.warn("Error detecting OS version: {}", e.getMessage());
    }

    return null;
  }

  private static String detectBrowserName(String userAgent) {
    String lowerUA = userAgent.toLowerCase();

    if (lowerUA.contains("postman")) return "Postman";
    if (lowerUA.contains("edg")) return "Edge";
    if (lowerUA.contains("chrome") && !lowerUA.contains("edg")) return "Chrome";
    if (lowerUA.contains("firefox")) return "Firefox";
    if (lowerUA.contains("safari") && !lowerUA.contains("chrome")) return "Safari";
    if (lowerUA.contains("opera") || lowerUA.contains("opr")) return "Opera";

    return null;
  }

  private static String detectBrowserVersion(String userAgent, String browserName) {
    if (browserName == null) return null;

    try {
      Pattern pattern = null;

      switch (browserName) {
        case "Chrome":
          pattern = Pattern.compile("Chrome/([0-9.]+)");
          break;
        case "Firefox":
          pattern = Pattern.compile("Firefox/([0-9.]+)");
          break;
        case "Safari":
          pattern = Pattern.compile("Version/([0-9.]+)");
          break;
        case "Edge":
          pattern = Pattern.compile("Edg/([0-9.]+)");
          break;
        case "Opera":
          pattern = Pattern.compile("(?:Opera|OPR)/([0-9.]+)");
          break;
        case "Postman":
          pattern = Pattern.compile("Postman/([0-9.]+)");
          break;
      }

      if (pattern != null) {
        Matcher matcher = pattern.matcher(userAgent);
        if (matcher.find()) {
          return matcher.group(1);
        }
      }
    } catch (Exception e) {
      log.warn("Error detecting browser version: {}", e.getMessage());
    }

    return null;
  }

  private static String generateDeviceName(
      String deviceType, String osName, String osVersion, String browserName) {
    StringBuilder name = new StringBuilder();

    name.append(deviceType);

    if (osName != null && !osName.equals("Unknown")) {
      name.append(" - ").append(osName);
      if (osVersion != null) {
        name.append(" ").append(osVersion);
      }
    }

    if (browserName != null) {
      name.append(" (").append(browserName).append(")");
    }

    return name.toString();
  }

  private static String extractIpAddress(HttpServletRequest request) {
    String[] headerNames = {
      "X-Forwarded-For",
      "X-Real-IP",
      "Proxy-Client-IP",
      "WL-Proxy-Client-IP",
      "HTTP_X_FORWARDED_FOR",
      "HTTP_X_FORWARDED",
      "HTTP_X_CLUSTER_CLIENT_IP",
      "HTTP_CLIENT_IP",
      "HTTP_FORWARDED_FOR",
      "HTTP_FORWARDED",
      "HTTP_VIA",
      "REMOTE_ADDR"
    };

    for (String header : headerNames) {
      String ip = request.getHeader(header);
      if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
        if (ip.contains(",")) {
          ip = ip.split(",")[0].trim();
        }
        return ip;
      }
    }

    return request.getRemoteAddr();
  }

  private static String normalizeDeviceType(String deviceType) {
    if (deviceType == null) return "WEB";

    String normalized = deviceType.toUpperCase();
    switch (normalized) {
      case "MOBILE":
      case "PHONE":
      case "SMARTPHONE":
        return "MOBILE";
      case "TABLET":
      case "IPAD":
        return "TABLET";
      case "DESKTOP":
      case "PC":
      case "COMPUTER":
        return "DESKTOP";
      default:
        return "WEB";
    }
  }

  private static String normalizeClientType(String clientType) {
    if (clientType == null) return "MOBILE"; // default to mobile for backwards compatibility
    return clientType.toUpperCase().equals("BROWSER") ? "BROWSER" : "MOBILE";
  }

  private static DeviceInfo createDefaultDeviceInfo(String ipAddress) {
    return DeviceInfo.builder()
        .deviceName("Unknown Device")
        .deviceType("WEB")
        .osName("Unknown")
        .osVersion(null)
        .browserName(null)
        .browserVersion(null)
        .userAgent("Unknown")
        .ipAddress(ipAddress)
        .build();
  }
}

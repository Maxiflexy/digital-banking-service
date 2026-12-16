package com.fundquest.digitalbanking.common.helper;

import jakarta.servlet.http.HttpServletRequest;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

@UtilityClass
public class ClientHelper {

  public String getUserAgent(HttpServletRequest request) {
    String userAgent = request.getHeader("User-Agent");
    return StringUtils.isBlank(userAgent) ? "Unknown" : userAgent;
  }

  public String extractClientIp(HttpServletRequest request) {
    String ip = request.getHeader("X-Forwarded-For");
    if (StringUtils.isNotBlank(ip)) {
      // X-Forwarded-For can contain multiple IPs, get the first one
      return ip.split(",")[0].trim();
    }

    ip = request.getHeader("X-Real-IP");
    if (StringUtils.isNotBlank(ip)) {
      return ip;
    }

    ip = request.getHeader("Proxy-Client-IP");
    if (StringUtils.isNotBlank(ip)) {
      return ip;
    }

    ip = request.getHeader("WL-Proxy-Client-IP");
    if (StringUtils.isNotBlank(ip)) {
      return ip;
    }

    return request.getRemoteAddr();
  }

  public String truncatePayload(String payload, int maxLength) {
    if (StringUtils.isBlank(payload) || payload.length() <= maxLength) {
      return payload;
    }
    return payload.substring(0, maxLength) + "... [TRUNCATED]";
  }
}

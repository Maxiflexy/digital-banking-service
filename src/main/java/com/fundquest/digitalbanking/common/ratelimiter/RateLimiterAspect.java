package com.fundquest.digitalbanking.common.ratelimiter;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

import com.fundquest.digitalbanking.exception.RateLimitException;
import com.fundquest.digitalbanking.util.RedisCacheUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class RateLimiterAspect {

  private final HttpServletRequest request;
  private final RateLimiterConfig rateLimiterConfig;
  private final RedisTemplate<String, Object> objectRedisTemplate;
  private final RedisCacheUtil redisCacheUtil;

  @Around("@annotation(RateLimiter)")
  public Object rateLimited(ProceedingJoinPoint joinPoint) throws Throwable {
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    Method method = signature.getMethod();

    RateLimiter rateLimiter = method.getAnnotation(RateLimiter.class);
    RateLimiterConfig.RateLimiterConfigInstance config =
        rateLimiterConfig.getRateLimiterConfig(rateLimiter.name());

    String key = getRateLimitKey(rateLimiter.name());
    String blacklistKey = "ratelimit:blacklist:" + key;

    // Check if blacklisted
    if (isBlacklisted(blacklistKey)) {
      log.warn("Request blocked - blacklisted: {}", key);
      throw new RateLimitException(MSG_BLACKLISTED, BLACKLISTED);
    }

    // Check rate limit
    if (!isAllowed(key, blacklistKey, config)) {
      throw new RateLimitException(MSG_RATE_LIMIT_EXCEEDED, RATE_LIMIT_EXCEEDED);
    }

    // Proceed with method execution
    return joinPoint.proceed();
  }

  /**
   * Generate rate limit key based on: 1. Authorization token (if present) 2. Phone number from
   * request body (for registration) 3. IP address (fallback)
   */
  private String getRateLimitKey(String limiterName) {
    String identifier;

    String authHeader = request.getHeader("Authorization");
    if (StringUtils.isNotBlank(authHeader)) {
      identifier = authHeader;
    } else {
      // For unauthenticated requests, use IP + phone number (if available)
      String ipAddress = getClientIpAddress();

      // Try to extract phone number from decrypted request body
      String phoneNumber = extractPhoneNumberFromRequest();

      if (StringUtils.isNotBlank(phoneNumber)) {
        identifier = ipAddress + "::" + phoneNumber;
      } else {
        identifier = ipAddress;
      }
    }

    // Hash the identifier for privacy
    String hashed = DigestUtils.sha256Hex(identifier);

    return String.format("ratelimit:%s:%s", limiterName, hashed);
  }

  /** Check if request is allowed based on rate limit */
  private boolean isAllowed(
      String key, String blacklistKey, RateLimiterConfig.RateLimiterConfigInstance config) {

    Long count = objectRedisTemplate.opsForValue().increment(key);

    if (count == null) {
      log.warn("Rate limiter skipped - Redis unavailable for key: {}", key);
      return true; // Fail open if Redis is down
    }

    // Set expiration on first request
    if (count == 1L) {
      objectRedisTemplate.expire(key, config.getTimeWindow(), TimeUnit.SECONDS);
    }

    // Check if threshold exceeded (trigger blacklist)
    if (count > config.getBlackListThreshold()) {
      blacklist(blacklistKey, config.getBlackListDuration());
      log.warn(
          "Blacklisted key {} for {}s due to abuse (count: {})",
          blacklistKey,
          config.getBlackListDuration(),
          count);
      return false;
    }

    return count <= config.getMaxRequests();
  }

  /** Check if key is blacklisted */
  private boolean isBlacklisted(String blacklistKey) {
    return redisCacheUtil.hasKey(blacklistKey);
  }

  /** Add key to blacklist */
  private void blacklist(String blacklistKey, int durationSeconds) {
    redisCacheUtil.cacheString(blacklistKey, "1", durationSeconds);
  }

  /** Extract phone number from request attribute (set by DecryptedRequestWrapper) */
  private String extractPhoneNumberFromRequest() {
    try {
      Object decryptedBody = request.getAttribute("DECRYPTED_REQUEST_BODY");
      if (decryptedBody != null) {
        String body = decryptedBody.toString();
        // Simple extraction for phone number field
        if (body.contains("phoneNumber")) {
          // Extract phone number from JSON
          int start = body.indexOf("\"phoneNumber\"") + 16;
          int end = body.indexOf("\"", start);
          if (start > 15 && end > start) {
            return body.substring(start, end);
          }
        }
      }
    } catch (Exception e) {
      log.debug("Could not extract phone number from request: {}", e.getMessage());
    }
    return null;
  }

  /** Get client IP address (handles proxies) */
  private String getClientIpAddress() {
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
      if (StringUtils.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
        // X-Forwarded-For can contain multiple IPs, take the first one
        if (ip.contains(",")) {
          ip = ip.split(",")[0].trim();
        }
        return ip;
      }
    }

    return request.getRemoteAddr();
  }
}

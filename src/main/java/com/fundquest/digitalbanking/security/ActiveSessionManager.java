package com.fundquest.digitalbanking.security;

import static com.fundquest.digitalbanking.common.constant.AppConstants.BLACKLIST_TOKEN_PREFIX;

import com.fundquest.digitalbanking.util.RedisCacheUtil;
import com.fundquest.jwt.service.JwtService;
import io.jsonwebtoken.Claims;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ActiveSessionManager {

  public static final String SESSION_ACTIVE_PREFIX = "session:active:";
  private static final String DELIMITER = "|";

  private final RedisCacheUtil cacheUtil;
  private final JwtService jwtService;

  /**
   * Records the session for a device. Any existing sessions across all devices are invalidated
   * first so only one active session exists at a time.
   */
  public void trackSession(
      String userId,
      String deviceFingerprint,
      String accessToken,
      String refreshToken,
      long ttlSeconds) {

    // Invalidate every existing session before creating the new one
    Set<String> existingKeys = cacheUtil.getKeysByPattern(SESSION_ACTIVE_PREFIX + userId + ":*");
    for (String existing : existingKeys) {
      String value = cacheUtil.getCachedString(existing);
      if (value != null) {
        String[] parts = value.split("\\|", 2);
        if (parts.length == 2) {
          blacklistIfValid(parts[0]);
          blacklistIfValid(parts[1]);
        }
        cacheUtil.deleteKey(existing);
      }
    }
    if (!existingKeys.isEmpty()) {
      log.info(
          "Invalidated {} prior session(s) for userId={} on new login",
          existingKeys.size(),
          userId);
    }

    cacheUtil.cacheString(
        sessionKey(userId, deviceFingerprint), accessToken + DELIMITER + refreshToken, ttlSeconds);
  }

  /**
   * Returns true if the supplied refresh token belongs to any of this user's active device
   * sessions.
   */
  public boolean isCurrentRefreshToken(String userId, String refreshToken) {
    return findFingerprintByRefreshToken(userId, refreshToken) != null;
  }

  /**
   * Finds the device fingerprint whose session holds the given refresh token. Returns null if not
   * found.
   */
  public String findFingerprintByRefreshToken(String userId, String refreshToken) {
    Set<String> keys = cacheUtil.getKeysByPattern(SESSION_ACTIVE_PREFIX + userId + ":*");
    String prefix = SESSION_ACTIVE_PREFIX + userId + ":";
    for (String key : keys) {
      String existing = cacheUtil.getCachedString(key);
      if (existing != null) {
        String[] parts = existing.split("\\|", 2);
        if (parts.length == 2 && parts[1].equals(refreshToken)) {
          return key.substring(prefix.length());
        }
      }
    }
    return null;
  }

  /**
   * Finds the device fingerprint whose session holds the given access token. Returns null if not
   * found.
   */
  public String findFingerprintByAccessToken(String userId, String accessToken) {
    Set<String> keys = cacheUtil.getKeysByPattern(SESSION_ACTIVE_PREFIX + userId + ":*");
    String prefix = SESSION_ACTIVE_PREFIX + userId + ":";
    for (String key : keys) {
      String existing = cacheUtil.getCachedString(key);
      if (existing != null) {
        String[] parts = existing.split("\\|", 2);
        if (parts.length == 2 && parts[0].equals(accessToken)) {
          return key.substring(prefix.length());
        }
      }
    }
    return null;
  }

  /** Updates the stored access token for a specific device session after a successful refresh. */
  public void updateAccessToken(
      String userId, String deviceFingerprint, String newAccessToken, long ttlSeconds) {
    String key = sessionKey(userId, deviceFingerprint);
    String existing = cacheUtil.getCachedString(key);
    if (existing != null) {
      String[] parts = existing.split("\\|", 2);
      if (parts.length == 2) {
        cacheUtil.cacheString(key, newAccessToken + DELIMITER + parts[1], ttlSeconds);
      }
    }
  }

  /**
   * Clears the active session for a specific device and blacklists both tokens. Called on explicit
   * device logout.
   */
  public void clearSession(String userId, String deviceFingerprint) {
    String key = sessionKey(userId, deviceFingerprint);
    String existing = cacheUtil.getCachedString(key);
    if (existing != null) {
      String[] parts = existing.split("\\|", 2);
      if (parts.length == 2) {
        blacklistIfValid(parts[0]);
        blacklistIfValid(parts[1]);
      }
      cacheUtil.deleteKey(key);
    }
    log.debug("Cleared session for userId={}, device={}", userId, deviceFingerprint);
  }

  /**
   * Clears all active sessions for a user except the specified device. Used by "Terminate all other
   * sessions".
   */
  public int clearAllSessionsExcept(String userId, String currentFingerprint) {
    Set<String> keys = cacheUtil.getKeysByPattern(SESSION_ACTIVE_PREFIX + userId + ":*");
    String currentKey = sessionKey(userId, currentFingerprint);
    int cleared = 0;
    for (String key : keys) {
      if (!key.equals(currentKey)) {
        String existing = cacheUtil.getCachedString(key);
        if (existing != null) {
          String[] parts = existing.split("\\|", 2);
          if (parts.length == 2) {
            blacklistIfValid(parts[0]);
            blacklistIfValid(parts[1]);
          }
          cacheUtil.deleteKey(key);
          cleared++;
        }
      }
    }
    log.info("Cleared {} other session(s) for userId={}", cleared, userId);
    return cleared;
  }

  /** Clears ALL active sessions for a user. Called on password reset. */
  public void clearAllSessions(String userId) {
    Set<String> keys = cacheUtil.getKeysByPattern(SESSION_ACTIVE_PREFIX + userId + ":*");
    for (String key : keys) {
      String existing = cacheUtil.getCachedString(key);
      if (existing != null) {
        String[] parts = existing.split("\\|", 2);
        if (parts.length == 2) {
          blacklistIfValid(parts[0]);
          blacklistIfValid(parts[1]);
        }
        cacheUtil.deleteKey(key);
      }
    }
    log.info("Cleared all sessions for userId={}", userId);
  }

  /** Returns all device fingerprints that have an active session for the given user. */
  public Set<String> getActiveFingerprints(String userId) {
    Set<String> keys = cacheUtil.getKeysByPattern(SESSION_ACTIVE_PREFIX + userId + ":*");
    String prefix = SESSION_ACTIVE_PREFIX + userId + ":";
    Set<String> fingerprints = new java.util.HashSet<>();
    for (String key : keys) {
      fingerprints.add(key.substring(prefix.length()));
    }
    return fingerprints;
  }

  private String sessionKey(String userId, String fingerprint) {
    return SESSION_ACTIVE_PREFIX + userId + ":" + fingerprint;
  }

  private void blacklistIfValid(String token) {
    try {
      Claims claims = jwtService.getClaims(token);
      long remainingMs = claims.getExpiration().getTime() - System.currentTimeMillis();
      long remainingSeconds = TimeUnit.MILLISECONDS.toSeconds(remainingMs);
      if (remainingSeconds > 0) {
        cacheUtil.cacheString(BLACKLIST_TOKEN_PREFIX + token, "superseded", remainingSeconds);
      }
    } catch (Exception e) {
      // Token already expired or malformed — nothing to blacklist
    }
  }
}

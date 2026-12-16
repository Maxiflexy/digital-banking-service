package com.fundquest.digitalbanking.util;

import java.util.Set;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RedisCacheUtil {

  private final RedisTemplate<String, String> stringRedisTemplate;
  private final RedisTemplate<String, Object> objectRedisTemplate;

  public RedisCacheUtil(
      RedisTemplate<String, String> stringRedisTemplate,
      @Qualifier("objectRedisTemplate") RedisTemplate<String, Object> objectRedisTemplate) {
    this.stringRedisTemplate = stringRedisTemplate;
    this.objectRedisTemplate = objectRedisTemplate;
  }

  /** Cache a string value with TTL */
  public void cacheString(String key, String value, long ttl) {
    try {
      stringRedisTemplate.opsForValue().set(key, value, ttl, TimeUnit.SECONDS);
    } catch (Exception e) {
      throw e;
    }
  }

  /** Cache a string value with default TTL (10 minutes) */
  public void cacheString(String key, String value) {
    cacheString(key, value, 10L * 60L);
  }

  /** Get a cached string value */
  public String getCachedString(String key) {
    try {
      return stringRedisTemplate.opsForValue().get(key);
    } catch (Exception e) {
      return null;
    }
  }

  /** Cache an object with default TTL (10 minutes) */
  public void cacheObject(String key, Object value) {
    cacheObject(key, value, 10L * 60L);
  }

  /** Cache an object with TTL */
  public void cacheObject(String key, Object value, long ttl) {
    try {
      objectRedisTemplate.opsForValue().set(key, value, ttl, TimeUnit.SECONDS);
    } catch (Exception e) {
      throw e;
    }
  }

  /** Get a cached object */
  @SuppressWarnings("unchecked")
  public <T> T getCachedObject(String key, Class<T> type) {
    try {
      Object value = objectRedisTemplate.opsForValue().get(key);
      if (value == null) {
        return null;
      }
      return type.cast(value);
    } catch (Exception e) {
      log.error(
          "Failed to deserialize cached object: key={}, expectedType={}, error={}",
          key,
          type.getName(),
          e.getMessage(),
          e);
      return null;
    }
  }

  /** Check if a key exists in Redis */
  public boolean hasKey(String key) {
    try {
      return stringRedisTemplate.hasKey(key);
    } catch (Exception e) {
      return false;
    }
  }

  /** Delete a key from Redis */
  public void deleteKey(String key) {
    try {
      stringRedisTemplate.delete(key);
    } catch (Exception e) {
      log.error("Failed to delete key: key={}, error={}", key, e.getMessage());
    }
  }

  /** Delete an object key from Redis */
  public boolean deleteKeyObject(String key) {
    try {
      boolean deleted = objectRedisTemplate.delete(key);
      if (deleted) {
        log.debug("Deleted object key: {}", key);
      }
      return deleted;
    } catch (Exception e) {
      log.error("Failed to delete object key: key={}, error={}", key, e.getMessage());
      return false;
    }
  }

  /** Delete all keys matching a pattern CAUTION: This can be expensive for large datasets */
  public long deleteKeysByPattern(String pattern) {
    try {
      Set<String> keys = stringRedisTemplate.keys(pattern);

      if (keys.isEmpty()) {
        log.debug("No keys found for pattern: {}", pattern);
        return 0;
      }

      long count = stringRedisTemplate.delete(keys);
      log.info("Deleted {} keys matching pattern: {}", count, pattern);
      return count;

    } catch (Exception e) {
      log.error("Failed to delete keys by pattern: pattern={}, error={}", pattern, e.getMessage());
      return 0;
    }
  }

  /** Get time to live for a key */
  public long getTtl(String key) {
    try {
      return stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
    } catch (Exception e) {
      log.error("Failed to get TTL: key={}, error={}", key, e.getMessage());
      return -2;
    }
  }

  /** Set expiry time for a key */
  public boolean expire(String key, long ttl) {
    try {
      return stringRedisTemplate.expire(key, ttl, TimeUnit.SECONDS);
    } catch (Exception e) {
      log.error("Failed to set expiry: key={}, ttl={}, error={}", key, ttl, e.getMessage());
      return false;
    }
  }

  /** Increment a numeric value stored as string */
  public Long increment(String key) {
    try {
      return stringRedisTemplate.opsForValue().increment(key);
    } catch (Exception e) {
      log.error("Failed to increment: key={}, error={}", key, e.getMessage());
      return null;
    }
  }

  /** Increment a numeric value by delta */
  public Long increment(String key, long delta) {
    try {
      return stringRedisTemplate.opsForValue().increment(key, delta);
    } catch (Exception e) {
      log.error("Failed to increment: key={}, delta={}, error={}", key, delta, e.getMessage());
      return null;
    }
  }

  /**
   * Increment a counter and set TTL on the first increment only. Subsequent increments preserve the
   * original expiry window.
   */
  public Long incrementAndExpire(String key, long ttlSeconds) {
    try {
      Long count = stringRedisTemplate.opsForValue().increment(key);
      if (count != null && count == 1) {
        stringRedisTemplate.expire(key, ttlSeconds, TimeUnit.SECONDS);
      }
      return count;
    } catch (Exception e) {
      log.error("Failed to incrementAndExpire: key={}, error={}", key, e.getMessage());
      return null;
    }
  }

  /** Return all keys matching a pattern. Use sparingly — O(N) over all Redis keys. */
  public Set<String> getKeysByPattern(String pattern) {
    try {
      Set<String> keys = stringRedisTemplate.keys(pattern);
      return keys != null ? keys : Set.of();
    } catch (Exception e) {
      log.error("Failed to get keys by pattern: pattern={}, error={}", pattern, e.getMessage());
      return Set.of();
    }
  }

  /** Check if Redis connection is healthy */
  public boolean isHealthy() {
    try {
      String testKey = "health:check";
      cacheString(testKey, "OK", 5);
      String result = getCachedString(testKey);
      deleteKey(testKey);
      return "OK".equals(result);
    } catch (Exception e) {
      log.error("Redis health check failed: {}", e.getMessage());
      return false;
    }
  }
}

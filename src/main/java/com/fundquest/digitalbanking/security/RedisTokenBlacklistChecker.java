package com.fundquest.digitalbanking.security;

import static com.fundquest.digitalbanking.common.constant.AppConstants.BLACKLIST_TOKEN_PREFIX;

import com.fundquest.digitalbanking.util.RedisCacheUtil;
import com.fundquest.jwt.spi.TokenBlacklistChecker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RedisTokenBlacklistChecker implements TokenBlacklistChecker {

  private final RedisCacheUtil redisCacheUtil;

  @Override
  public boolean isBlacklisted(String token) {
    return redisCacheUtil.hasKey(BLACKLIST_TOKEN_PREFIX + token);
  }
}

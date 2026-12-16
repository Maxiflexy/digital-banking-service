package com.fundquest.digitalbanking.onboarding.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fundquest.digitalbanking.exception.AccountLockedException;
import com.fundquest.digitalbanking.exception.AuthenticationException;
import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.onboarding.dto.request.ValidatePinRequest;
import com.fundquest.digitalbanking.onboarding.dto.response.ValidatePinResponse;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.util.BiometricUtil;
import com.fundquest.digitalbanking.util.RedisCacheUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class PinValidationService {

  private final UserRepository userRepository;
  private final BiometricUtil biometricUtil;
  private final PasswordEncoder passwordEncoder;
  private final RedisCacheUtil cacheUtil;

  public ValidatePinResponse validatePin(
      ValidatePinRequest request, HttpServletRequest httpRequest) {
    boolean hasPin = StringUtils.hasText(request.getTransactionPin());
    boolean hasBiometric = StringUtils.hasText(request.getBiometricToken());

    if (!hasPin && !hasBiometric) {
      throw new BadRequestException(MSG_PIN_OR_BIOMETRIC_REQUIRED, PIN_OR_BIOMETRIC_REQUIRED);
    }

    String userId = getCurrentUserId();
    ensurePinNotLocked(userId);

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    if (hasBiometric) {
      biometricUtil.validateBiometricCredential(request.getBiometricToken(), userId, httpRequest);
    } else {
      validateTransactionPin(request.getTransactionPin(), user);
    }

    String cacheKey = PIN_AUTH_TOKEN_CACHE_PREFIX + userId;
    String existingToken = cacheUtil.getCachedString(cacheKey);
    if (existingToken != null) {
      long remainingTtl = Math.max(1, cacheUtil.getTtl(cacheKey));
      log.info("Returning existing pinAuthToken for userId: {}", userId);
      return ValidatePinResponse.builder()
          .pinAuthToken(existingToken)
          .expiresIn(remainingTtl)
          .build();
    }

    String pinAuthToken = UUID.randomUUID().toString();
    cacheUtil.cacheString(cacheKey, pinAuthToken, PIN_AUTH_TOKEN_TTL_SECONDS);
    log.info("pinAuthToken issued for userId: {}", userId);

    return ValidatePinResponse.builder()
        .pinAuthToken(pinAuthToken)
        .expiresIn(PIN_AUTH_TOKEN_TTL_SECONDS)
        .build();
  }

  public void verifyAndConsume(String pinAuthToken, String userId) {
    String cacheKey = PIN_AUTH_TOKEN_CACHE_PREFIX + userId;
    String cached = cacheUtil.getCachedString(cacheKey);
    if (cached == null || !cached.equals(pinAuthToken)) {
      throw new AuthenticationException(MSG_INVALID_PIN_AUTH_TOKEN, INVALID_PIN_AUTH_TOKEN);
    }
    cacheUtil.deleteKey(cacheKey);
  }

  private void validateTransactionPin(String pin, User user) {
    if (!StringUtils.hasText(user.getTransactionPin())) {
      throw new AuthenticationException(MSG_TRANSACTION_PIN_NOT_SET, TRANSACTION_PIN_NOT_SET);
    }
    verifyPinWithAttemptLimit(pin, user, MSG_INCORRECT_TRANSACTION_PIN, INCORRECT_TRANSACTION_PIN);
  }

  public void verifyPinWithAttemptLimit(
      String pin, User user, String incorrectMessage, String incorrectCode) {
    String userId = user.getId();
    ensurePinNotLocked(userId);

    String attemptsKey = PIN_ATTEMPTS_CACHE_PREFIX + userId;
    Long attempts = cacheUtil.incrementAndExpire(attemptsKey, PIN_ATTEMPTS_WINDOW_SECONDS);
    if (attempts != null && attempts > MAX_FAILED_PIN_ATTEMPTS) {
      throw pinLocked(PIN_LOCK_DURATION_SECONDS);
    }

    if (passwordEncoder.matches(pin, user.getTransactionPin())) {
      cacheUtil.deleteKey(attemptsKey);
      return;
    }

    log.warn("Incorrect transaction PIN attempt {} for userId: {}", attempts, userId);

    if (attempts == null) {
      throw new AuthenticationException(incorrectMessage, incorrectCode);
    }
    if (attempts >= MAX_FAILED_PIN_ATTEMPTS) {
      cacheUtil.cacheString(PIN_LOCK_CACHE_PREFIX + userId, "LOCKED", PIN_LOCK_DURATION_SECONDS);
      cacheUtil.deleteKey(attemptsKey);
      log.warn("Transaction PIN locked for userId: {}", userId);
      throw pinLocked(PIN_LOCK_DURATION_SECONDS);
    }
    throw new AuthenticationException(
        incorrectMessage, incorrectCode, (int) (MAX_FAILED_PIN_ATTEMPTS - attempts));
  }

  private void ensurePinNotLocked(String userId) {
    String lockKey = PIN_LOCK_CACHE_PREFIX + userId;
    if (cacheUtil.hasKey(lockKey)) {
      throw pinLocked(Math.max(1, cacheUtil.getTtl(lockKey)));
    }
  }

  private AccountLockedException pinLocked(long seconds) {
    return new AccountLockedException(MSG_TRANSACTION_PIN_LOCKED, TRANSACTION_PIN_LOCKED, seconds);
  }
}

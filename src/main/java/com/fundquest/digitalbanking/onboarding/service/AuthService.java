package com.fundquest.digitalbanking.onboarding.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.kafka.topic.FundquestTopics.CUSTOMER_LOGIN;

import com.fundquest.digitalbanking.email.service.EmailService;
import com.fundquest.digitalbanking.exception.AccountLockedException;
import com.fundquest.digitalbanking.exception.AuthenticationException;
import com.fundquest.digitalbanking.exception.RateLimitException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.gateway.RetailAccountServiceGateway;
import com.fundquest.digitalbanking.kafka.outbox.OutboxService;
import com.fundquest.digitalbanking.models.entity.DeviceLoginHistory;
import com.fundquest.digitalbanking.models.entity.DeviceVerificationSession;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.entity.UserDevice;
import com.fundquest.digitalbanking.models.enumeration.OtpFormat;
import com.fundquest.digitalbanking.models.enumeration.UserStatus;
import com.fundquest.digitalbanking.onboarding.dto.request.*;
import com.fundquest.digitalbanking.onboarding.dto.response.*;
import com.fundquest.digitalbanking.onboarding.dto.response.RefreshTokenResponse;
import com.fundquest.digitalbanking.onboarding.mapper.AuthMapper;
import com.fundquest.digitalbanking.repository.DeviceLoginHistoryRepository;
import com.fundquest.digitalbanking.repository.UserDeviceRepository;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.security.ActiveSessionManager;
import com.fundquest.digitalbanking.sms.service.SmsService;
import com.fundquest.digitalbanking.util.*;
import com.fundquest.digitalbanking.util.SecurityUtil;
import com.fundquest.jwt.service.JwtService;
import com.github.f4b6a3.ulid.UlidCreator;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fundquest.account.client.generated.model.MiddlewareCustomerResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

  private final UserRepository userRepository;
  private final UserDeviceRepository userDeviceRepository;
  private final DeviceLoginHistoryRepository deviceLoginHistoryRepository;
  private final RetailAccountServiceGateway retailAccountServiceGateway;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final RedisCacheUtil cacheUtil;
  private final AuthMapper authMapper;
  private final DeviceService deviceService;
  private final BiometricService biometricService;
  private final EmailService emailService;
  private final SmsService smsService;
  private final ActiveSessionManager activeSessionManager;
  private final OutboxService outboxService;
  private final PasswordHistoryService passwordHistoryService;

  @Value("${fundquest.jwt.access-token-expiration:3600}")
  private int accessTokenExpiration;

  @Value("${fundquest.jwt.refresh-token-expiration:3600}")
  private int refreshTokenExpiration;

  @Transactional
  public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
    String identifier = request.getIdentifier().trim();
    LoginIdentifierUtil.IdentifierType identifierType = LoginIdentifierUtil.detect(identifier);

    User user =
        switch (identifierType) {
          case EMAIL ->
              userRepository
                  .findByEmail(identifier.toLowerCase())
                  .orElseThrow(
                      () ->
                          new AuthenticationException(
                              MSG_INVALID_CREDENTIALS, INVALID_CREDENTIALS));
          case PHONE_NUMBER ->
              userRepository
                  .findByPhoneNumber(RegistrationHelper.normalizePhoneNumber(identifier))
                  .orElseThrow(
                      () ->
                          new AuthenticationException(
                              MSG_INVALID_CREDENTIALS, INVALID_CREDENTIALS));
          case ACCOUNT_NUMBER -> {
            MiddlewareCustomerResponse customerByAccount;
            try {
              customerByAccount =
                  retailAccountServiceGateway.getCustomerByAccountNumber(identifier);
            } catch (Exception e) {
              log.warn("Account lookup failed for account number during login: {}", identifier);
              throw new AuthenticationException(MSG_INVALID_CREDENTIALS, INVALID_CREDENTIALS);
            }
            if (customerByAccount == null) {
              throw new AuthenticationException(MSG_INVALID_CREDENTIALS, INVALID_CREDENTIALS);
            }
            String customerIdStr = toStringValue(customerByAccount.getCustomerId());
            if (customerIdStr == null || customerIdStr.isBlank()) {
              throw new AuthenticationException(MSG_INVALID_CREDENTIALS, INVALID_CREDENTIALS);
            }
            Integer customerId;
            try {
              customerId = Integer.parseInt(customerIdStr);
            } catch (NumberFormatException e) {
              throw new AuthenticationException(MSG_INVALID_CREDENTIALS, INVALID_CREDENTIALS);
            }
            yield userRepository
                .findByCbaCustomerId(customerId)
                .orElseThrow(
                    () ->
                        new AuthenticationException(MSG_INVALID_CREDENTIALS, INVALID_CREDENTIALS));
          }
        };

    String lockKey = LOGIN_LOCK_CACHE_PREFIX + user.getId();
    if (cacheUtil.hasKey(lockKey)) {
      long remaining = Math.max(0, cacheUtil.getTtl(lockKey));
      log.warn("Locked account login attempt for userId: {}", user.getId());
      throw new AccountLockedException(MSG_ACCOUNT_LOCKED, ACCOUNT_LOCKED, remaining);
    }

    String cooloffKey = LOGIN_COOLOFF_CACHE_PREFIX + user.getId();
    if (cacheUtil.hasKey(cooloffKey)) {
      long remaining = Math.max(0, cacheUtil.getTtl(cooloffKey));
      log.warn("Cooloff account login attempt for userId: {}", user.getId());
      throw new AccountLockedException(MSG_ACCOUNT_COOLOFF, ACCOUNT_COOLOFF, remaining);
    }

    if (user.getStatus() != UserStatus.ACTIVE) {
      log.warn(
          "Inactive account login attempt: userId={}, status={}", user.getId(), user.getStatus());
      throw new AuthenticationException(MSG_ACCOUNT_INACTIVE, ACCOUNT_INACTIVE);
    }

    boolean passcodeLogin = StringUtils.hasText(request.getPasscode());
    boolean credentialValid;

    if (passcodeLogin) {
      if (!StringUtils.hasText(user.getPasscode())) {
        throw new AuthenticationException(MSG_PASSCODE_NOT_SET, PASSCODE_NOT_SET);
      }
      credentialValid = passwordEncoder.matches(request.getPasscode(), user.getPasscode());
    } else {
      credentialValid = passwordEncoder.matches(request.getPassword(), user.getPassword());
    }

    if (!credentialValid) {
      String attemptsKey = LOGIN_ATTEMPTS_CACHE_PREFIX + user.getId();
      String warnedKey = LOGIN_WARNED_CACHE_PREFIX + user.getId();
      String credentialLabel = passcodeLogin ? "OTP" : "password";

      // User already served cooloff — this failure triggers 1-hour lock
      if (cacheUtil.hasKey(warnedKey)) {
        cacheUtil.cacheString(lockKey, "LOCKED", ACCOUNT_LOCK_DURATION_SECONDS);
        cacheUtil.deleteKey(warnedKey);
        log.warn(
            "Account locked for 1 hour after failed {} post-cooloff for userId: {}",
            credentialLabel,
            user.getId());
        throw new AccountLockedException(
            MSG_ACCOUNT_LOCKED, ACCOUNT_LOCKED, ACCOUNT_LOCK_DURATION_SECONDS);
      }

      Long attempts = cacheUtil.incrementAndExpire(attemptsKey, LOGIN_COOLOFF_DURATION_SECONDS);

      if (attempts != null && attempts >= MAX_FAILED_LOGIN_ATTEMPTS) {
        // 3rd failure — start 15-min cooloff
        cacheUtil.cacheString(cooloffKey, "COOLOFF", LOGIN_COOLOFF_DURATION_SECONDS);
        cacheUtil.cacheString(warnedKey, "WARNED", LOGIN_WARNED_TTL_SECONDS);
        cacheUtil.deleteKey(attemptsKey);
        log.warn(
            "Account in 15-min cooloff after {} failed {} attempts for userId: {}",
            attempts,
            credentialLabel,
            user.getId());
        throw new AccountLockedException(
            MSG_ACCOUNT_COOLOFF, ACCOUNT_COOLOFF, LOGIN_COOLOFF_DURATION_SECONDS);
      }

      int attemptsLeft =
          attempts != null
              ? (int) (MAX_FAILED_LOGIN_ATTEMPTS - attempts)
              : MAX_FAILED_LOGIN_ATTEMPTS - 1;
      log.warn(
          "Failed {} login attempt {}/{} for userId: {}",
          credentialLabel,
          attempts,
          MAX_FAILED_LOGIN_ATTEMPTS,
          user.getId());
      String credentialErrorMsg = passcodeLogin ? MSG_INCORRECT_OTP : MSG_INCORRECT_PASSWORD;
      throw new AuthenticationException(credentialErrorMsg, INVALID_CREDENTIALS, attemptsLeft);
    }

    // Successful login — clear all failed-attempt state
    cacheUtil.deleteKey(LOGIN_ATTEMPTS_CACHE_PREFIX + user.getId());
    cacheUtil.deleteKey(LOGIN_WARNED_CACHE_PREFIX + user.getId());

    DeviceInfo loginDeviceInfo = DeviceInfoExtractor.extractDeviceInfo(httpRequest);
    String loginDeviceFingerprint = DeviceHelper.generateDeviceFingerprint(loginDeviceInfo);

    if (!user.getOnboardingComplete()) {
      TokenPair tokens = generateAndTrackSession(user, loginDeviceFingerprint, loginDeviceInfo);
      sendLoginNotification(user, loginDeviceInfo);
      return authMapper.toLoginResponse(
          user,
          tokens.accessToken(),
          (long) accessTokenExpiration,
          tokens.refreshToken(),
          (long) refreshTokenExpiration);
    }

    // Browser clients skip device verification but are still registered and tracked per device
    if (CLIENT_TYPE_BROWSER.equals(loginDeviceInfo.getClientType())) {
      deviceService.registerAndVerifyDevice(user, loginDeviceInfo);
      TokenPair tokens = generateAndTrackSession(user, loginDeviceFingerprint, loginDeviceInfo);
      log.info("Browser login for userId: {}", user.getId());
      sendLoginNotification(user, loginDeviceInfo);
      return authMapper.toLoginResponse(
          user,
          tokens.accessToken(),
          (long) accessTokenExpiration,
          tokens.refreshToken(),
          (long) refreshTokenExpiration);
    }

    // Mobile: full device fingerprint + verification flow
    boolean isDeviceVerified = deviceService.isDeviceVerified(user.getId(), loginDeviceFingerprint);

    if (!isDeviceVerified) {
      deviceService.invalidateAllVerifiedDevices(user.getId());

      deviceService.registerDevice(user, loginDeviceInfo, false);

      DeviceVerificationSession session =
          deviceService.createVerificationSession(user, loginDeviceFingerprint);

      return authMapper.toLoginResponseWithDeviceVerification(user, session.getSessionReference());
    }

    TokenPair tokens = generateAndTrackSession(user, loginDeviceFingerprint, loginDeviceInfo);
    deviceService.updateDeviceLastUsed(user.getId(), loginDeviceFingerprint);
    sendLoginNotification(user, loginDeviceInfo);

    return authMapper.toLoginResponse(
        user,
        tokens.accessToken(),
        (long) accessTokenExpiration,
        tokens.refreshToken(),
        (long) refreshTokenExpiration);
  }

  @Transactional
  public RefreshTokenResponse refresh(String authHeader) {
    if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
      throw new AuthenticationException(MSG_AUTHORIZATION_TOKEN_EMPTY, AUTHORIZATION_TOKEN_EMPTY);
    }

    String refreshToken = authHeader.substring(BEARER_PREFIX.length());

    if (!jwtService.validateToken(refreshToken)) {
      throw new AuthenticationException(MSG_INVALID_REFRESH_TOKEN, INVALID_REFRESH_TOKEN);
    }

    if (!jwtService.isRefreshToken(refreshToken)) {
      throw new AuthenticationException(MSG_INVALID_REFRESH_TOKEN, INVALID_REFRESH_TOKEN);
    }

    String userId = jwtService.extractUserId(refreshToken);
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(
                () ->
                    new AuthenticationException(MSG_INVALID_REFRESH_TOKEN, INVALID_REFRESH_TOKEN));

    if (user.getStatus() != UserStatus.ACTIVE) {
      throw new AuthenticationException(MSG_ACCOUNT_INACTIVE, ACCOUNT_INACTIVE);
    }

    String deviceFingerprint =
        activeSessionManager.findFingerprintByRefreshToken(userId, refreshToken);
    if (deviceFingerprint == null) {
      throw new AuthenticationException(MSG_INVALID_REFRESH_TOKEN, INVALID_REFRESH_TOKEN);
    }

    String newAccessToken =
        jwtService.generateAccessToken(
            user.getId(), user.getRole().name(), JwtClaims.forUser(user));

    activeSessionManager.updateAccessToken(
        userId, deviceFingerprint, newAccessToken, refreshTokenExpiration);

    return RefreshTokenResponse.builder()
        .accessToken(newAccessToken)
        .tokenType(TOKEN_TYPE_BEARER)
        .expiresIn((long) accessTokenExpiration)
        .build();
  }

  /** Signs in a user who has just proved who they are by another route, tracked like a login. */
  @Transactional
  public LoginResponse startSession(User user, HttpServletRequest httpRequest) {
    if (user.getStatus() != UserStatus.ACTIVE) {
      throw new AuthenticationException(MSG_ACCOUNT_INACTIVE, ACCOUNT_INACTIVE);
    }
    DeviceInfo deviceInfo = DeviceInfoExtractor.extractDeviceInfo(httpRequest);
    TokenPair tokens =
        generateAndTrackSession(
            user, DeviceHelper.generateDeviceFingerprint(deviceInfo), deviceInfo);
    return authMapper.toLoginResponse(
        user,
        tokens.accessToken(),
        (long) accessTokenExpiration,
        tokens.refreshToken(),
        (long) refreshTokenExpiration);
  }

  private TokenPair generateTokenPair(User user) {
    Map<String, Object> claims = JwtClaims.forUser(user);
    return new TokenPair(
        jwtService.generateAccessToken(user.getId(), user.getRole().name(), claims),
        jwtService.generateRefreshToken(user.getId(), user.getRole().name(), claims));
  }

  private TokenPair generateAndTrackSession(
      User user, String deviceFingerprint, DeviceInfo deviceInfo) {
    TokenPair tokens = generateTokenPair(user);
    activeSessionManager.trackSession(
        user.getId(),
        deviceFingerprint,
        tokens.accessToken(),
        tokens.refreshToken(),
        refreshTokenExpiration);
    outboxService.publish(CUSTOMER_LOGIN, authMapper.toCustomerLoginEvent(user, deviceInfo));
    if (!CLIENT_TYPE_BROWSER.equals(deviceInfo.getClientType())) {
      recordLoginHistory(user.getId(), deviceFingerprint, deviceInfo.getIpAddress());
    }
    return tokens;
  }

  private void recordLoginHistory(String userId, String deviceFingerprint, String ipAddress) {
    DeviceLoginHistory history = new DeviceLoginHistory();
    history.setUserId(userId);
    history.setDeviceFingerprint(deviceFingerprint);
    history.setIpAddress(ipAddress);
    history.setLoginAt(OffsetDateTime.now());
    deviceLoginHistoryRepository.save(history);
  }

  private DeviceInfo toDeviceInfo(UserDevice device) {
    return DeviceInfo.builder()
        .clientType(device.getDeviceType())
        .deviceId(device.getDeviceId())
        .deviceName(device.getDeviceName())
        .deviceType(device.getDeviceType())
        .osName(device.getOsName())
        .osVersion(device.getOsVersion())
        .browserName(device.getBrowserName())
        .browserVersion(device.getBrowserVersion())
        .userAgent(device.getUserAgent())
        .ipAddress(device.getLastUsedIpAddress())
        .build();
  }

  private void sendLoginNotification(User user, DeviceInfo deviceInfo) {
    if (StringUtils.hasText(user.getEmail())) {
      emailService.sendLoginNotification(
          user.getEmail(),
          AuthHelper.formatLoginTime(OffsetDateTime.now()),
          AuthHelper.buildDeviceInfoString(deviceInfo),
          "Lagos, Nigeria");
    }
  }

  @Transactional
  public InitiateDeviceVerificationResponse initiateDeviceVerification(
      InitiateDeviceVerificationRequest request) {

    DeviceVerificationSession session =
        deviceService.getSessionByReference(request.getSessionReference());

    User sessionUser = userRepository.findById(session.getUserId()).orElse(null);
    String userEmail =
        (sessionUser != null && StringUtils.hasText(sessionUser.getEmail()))
            ? sessionUser.getEmail()
            : null;

    String maskedPhone =
        deviceService.initiateDeviceVerification(request.getSessionReference(), session, userEmail);

    return InitiateDeviceVerificationResponse.builder()
        .sessionReference(request.getSessionReference())
        .message("Verification code sent successfully")
        .maskedPhoneNumber(maskedPhone)
        .build();
  }

  @Transactional
  public DeviceVerificationResponse verifyDeviceAndLogin(DeviceVerificationRequest request) {
    DeviceVerificationSession session =
        deviceService.getSessionByReference(request.getSessionReference());

    User user =
        userRepository
            .findById(session.getUserId())
            .orElseThrow(
                () -> new AuthenticationException(MSG_INVALID_CREDENTIALS, INVALID_CREDENTIALS));

    if (user.getStatus() != UserStatus.ACTIVE) {
      throw new AuthenticationException(MSG_ACCOUNT_INACTIVE, ACCOUNT_INACTIVE);
    }

    deviceService.verifyDevice(request);

    String verifiedFingerprint = session.getDeviceFingerprint();
    DeviceInfo verifiedDeviceInfo =
        userDeviceRepository
            .findByUserIdAndDeviceFingerprint(session.getUserId(), verifiedFingerprint)
            .map(this::toDeviceInfo)
            .orElse(null);
    TokenPair tokens = generateAndTrackSession(user, verifiedFingerprint, verifiedDeviceInfo);

    return authMapper.toDeviceVerificationResponse(
        user,
        tokens.accessToken(),
        (long) accessTokenExpiration,
        tokens.refreshToken(),
        (long) refreshTokenExpiration);
  }

  public LogoutResponse logout(String token) {
    if (!jwtService.validateToken(token)) {
      throw new AuthenticationException(MSG_INVALID_TOKEN, INVALID_TOKEN);
    }

    if (isTokenBlacklisted(token)) {
      throw new AuthenticationException(MSG_TOKEN_BLACKLISTED, TOKEN_BLACKLISTED);
    }

    String userId = jwtService.extractUserId(token);

    long remainingTtl = calculateRemainingTtl(token);

    if (remainingTtl <= 0) {
      log.warn("Attempting to blacklist expired token: userId={}", userId);
      throw new AuthenticationException(MSG_TOKEN_EXPIRED, TOKEN_EXPIRED);
    }

    // Find and clear the specific device session that owns this access token
    String fingerprint = activeSessionManager.findFingerprintByAccessToken(userId, token);
    if (fingerprint != null) {
      // clearSession blacklists both the access and refresh tokens for this device
      activeSessionManager.clearSession(userId, fingerprint);
    } else {
      // Session already gone or superseded — blacklist just the access token
      cacheUtil.cacheString(BLACKLIST_TOKEN_PREFIX + token, userId, remainingTtl);
    }

    outboxService.publish(CUSTOMER_LOGIN, authMapper.toCustomerLogoutEvent(userId));

    return authMapper.toLogoutResponse(MSG_LOGOUT_SUCCESS);
  }

  @Transactional
  public SetupPasscodeResponse setupPasscode(SetupPasscodeRequest request) {
    String userId = SecurityUtil.getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    user.setPasscode(passwordEncoder.encode(request.getPasscode()));
    userRepository.save(user);

    log.info("Passcode set up for userId: {}", userId);

    return SetupPasscodeResponse.builder()
        .message(MSG_PASSCODE_SETUP_SUCCESS)
        .passcodeEnabled(true)
        .build();
  }

  public void unlockAccount(String userId) {
    cacheUtil.deleteKey(LOGIN_LOCK_CACHE_PREFIX + userId);
    cacheUtil.deleteKey(LOGIN_COOLOFF_CACHE_PREFIX + userId);
    cacheUtil.deleteKey(LOGIN_WARNED_CACHE_PREFIX + userId);
    cacheUtil.deleteKey(LOGIN_ATTEMPTS_CACHE_PREFIX + userId);
    log.info("TEST: Account manually unlocked for userId: {}", userId);
  }

  public boolean isTokenBlacklisted(String token) {
    String blacklistKey = BLACKLIST_TOKEN_PREFIX + token;
    return cacheUtil.hasKey(blacklistKey);
  }

  private long calculateRemainingTtl(String token) {
    try {
      Claims claims = jwtService.getClaims(token);
      Date expiration = claims.getExpiration();
      Date now = new Date();

      long remainingMillis = expiration.getTime() - now.getTime();
      long remainingSeconds = TimeUnit.MILLISECONDS.toSeconds(remainingMillis);

      return Math.max(0, remainingSeconds);
    } catch (Exception e) {
      log.error("Failed to calculate remaining TTL for token", e);
      return 0;
    }
  }

  @Transactional
  public InitiatePasswordRecoveryResponse initiatePasswordRecovery(
      InitiatePasswordRecoveryRequest request) {

    boolean byEmail = StringUtils.hasText(request.getEmail());

    User user;
    String maskedContact;
    if (byEmail) {
      String email = request.getEmail().trim().toLowerCase();
      user =
          userRepository
              .findByEmail(email)
              .orElseThrow(
                  () -> new ResourceNotFoundException(MSG_EMAIL_NOT_FOUND, EMAIL_NOT_FOUND));
      maskedContact = RegistrationHelper.maskEmail(email);
    } else {
      String phoneNumber = RegistrationHelper.normalizePhoneNumber(request.getPhoneNumber());
      user =
          userRepository
              .findByPhoneNumber(phoneNumber)
              .orElseThrow(
                  () ->
                      new ResourceNotFoundException(
                          MSG_PHONE_NUMBER_NOT_FOUND, PHONE_NUMBER_NOT_FOUND));
      maskedContact = RegistrationHelper.maskPhoneNumber(phoneNumber);
    }

    String sessionReference = UlidCreator.getMonotonicUlid().toString();

    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);

    String otpCacheKey = AuthHelper.generatePasswordRecoveryOtpCacheKey(sessionReference);
    cacheUtil.cacheString(otpCacheKey, otp, PASSWORD_RECOVERY_OTP_TTL_SECONDS);

    String sessionCacheKey = AuthHelper.generatePasswordRecoverySessionCacheKey(sessionReference);
    cacheUtil.cacheString(sessionCacheKey, user.getId(), PASSWORD_RECOVERY_SESSION_TTL_SECONDS);

    if (byEmail) {
      emailService.sendVerifyOtp(user.getEmail(), otp);
    } else {
      smsService.sendOtp(user.getPhoneNumber(), otp);
    }

    return InitiatePasswordRecoveryResponse.builder()
        .sessionReference(sessionReference)
        .message("OTP sent successfully")
        .maskedPhoneNumber(maskedContact)
        .build();
  }

  @Transactional
  public ResendPasswordRecoveryOtpResponse resendPasswordRecoveryOtp(
      ResendPasswordRecoveryOtpRequest request) {

    // Validate the session still exists
    String sessionCacheKey =
        AuthHelper.generatePasswordRecoverySessionCacheKey(request.getSessionReference());
    String userId = cacheUtil.getCachedString(sessionCacheKey);

    if (userId == null) {
      throw new AuthenticationException(
          MSG_PASSWORD_RECOVERY_SESSION_EXPIRED, PASSWORD_RECOVERY_SESSION_EXPIRED);
    }

    String resendCountKey =
        OTP_RESEND_COUNT_PREFIX + "pwd-recovery:" + request.getSessionReference();
    Long sendCount = cacheUtil.incrementAndExpire(resendCountKey, OTP_RESEND_COUNTER_TTL_SECONDS);
    if (sendCount != null && sendCount > MAX_OTP_RESENDS_PER_SESSION) {
      throw new RateLimitException(MSG_OTP_RESEND_LIMIT_REACHED, OTP_RESEND_LIMIT_REACHED);
    }

    // Guard against resending after OTP was already verified
    String verifiedCacheKey =
        AuthHelper.generatePasswordRecoveryVerifiedCacheKey(request.getSessionReference());
    if (cacheUtil.hasKey(verifiedCacheKey)) {
      throw new AuthenticationException(
          MSG_PASSWORD_RECOVERY_OTP_ALREADY_VERIFIED, PASSWORD_RECOVERY_OTP_ALREADY_VERIFIED);
    }

    // Enforce per-session cooldown to prevent spam
    String cooldownCacheKey =
        AuthHelper.generatePasswordRecoveryResendCooldownCacheKey(request.getSessionReference());
    if (cacheUtil.hasKey(cooldownCacheKey)) {
      throw new AuthenticationException(
          MSG_PASSWORD_RECOVERY_RESEND_COOLDOWN, PASSWORD_RECOVERY_RESEND_COOLDOWN);
    }

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    // Invalidate old OTP and issue a new one
    String otpCacheKey =
        AuthHelper.generatePasswordRecoveryOtpCacheKey(request.getSessionReference());
    cacheUtil.deleteKey(otpCacheKey);

    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    cacheUtil.cacheString(otpCacheKey, otp, PASSWORD_RECOVERY_OTP_TTL_SECONDS);

    // Set cooldown so the user must wait before requesting again
    cacheUtil.cacheString(cooldownCacheKey, "1", PASSWORD_RECOVERY_RESEND_COOLDOWN_SECONDS);

    smsService.sendOtp(user.getPhoneNumber(), otp);

    return ResendPasswordRecoveryOtpResponse.builder()
        .sessionReference(request.getSessionReference())
        .message("OTP resent successfully")
        .maskedPhoneNumber(RegistrationHelper.maskPhoneNumber(user.getPhoneNumber()))
        .build();
  }

  @Transactional(readOnly = true)
  public VerifyPasswordRecoveryOtpResponse verifyPasswordRecoveryOtp(
      VerifyPasswordRecoveryOtpRequest request) {

    String sessionCacheKey =
        AuthHelper.generatePasswordRecoverySessionCacheKey(request.getSessionReference());
    String userId = cacheUtil.getCachedString(sessionCacheKey);

    if (userId == null) {
      throw new AuthenticationException(
          MSG_PASSWORD_RECOVERY_SESSION_EXPIRED, PASSWORD_RECOVERY_SESSION_EXPIRED);
    }

    String otpCacheKey =
        AuthHelper.generatePasswordRecoveryOtpCacheKey(request.getSessionReference());
    String cachedOtp = cacheUtil.getCachedString(otpCacheKey);

    if (cachedOtp == null || !cachedOtp.equals(request.getOtp())) {
      throw new AuthenticationException(
          MSG_PASSWORD_RECOVERY_OTP_INVALID, PASSWORD_RECOVERY_OTP_INVALID);
    }

    String verifiedCacheKey =
        AuthHelper.generatePasswordRecoveryVerifiedCacheKey(request.getSessionReference());
    cacheUtil.cacheString(verifiedCacheKey, "VERIFIED", PASSWORD_RECOVERY_SESSION_TTL_SECONDS);

    cacheUtil.deleteKey(otpCacheKey);

    return VerifyPasswordRecoveryOtpResponse.builder()
        .sessionReference(request.getSessionReference())
        .message("OTP verified successfully. You can now reset your password.")
        .otpVerified(true)
        .build();
  }

  @Transactional
  public ResetPasswordResponse resetPassword(ResetPasswordRequest request) {

    String sessionCacheKey =
        AuthHelper.generatePasswordRecoverySessionCacheKey(request.getSessionReference());
    String userId = cacheUtil.getCachedString(sessionCacheKey);

    if (userId == null) {
      throw new AuthenticationException(
          MSG_PASSWORD_RECOVERY_SESSION_INVALID, PASSWORD_RECOVERY_SESSION_INVALID);
    }

    String verifiedCacheKey =
        AuthHelper.generatePasswordRecoveryVerifiedCacheKey(request.getSessionReference());
    String verified = cacheUtil.getCachedString(verifiedCacheKey);

    if (verified == null || !verified.equals("VERIFIED")) {
      throw new AuthenticationException(
          MSG_PASSWORD_RECOVERY_OTP_NOT_VERIFIED, PASSWORD_RECOVERY_OTP_NOT_VERIFIED);
    }

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    passwordHistoryService.checkNotRecentlyUsed(request.getNewPassword(), user);
    passwordHistoryService.recordPasswordChange(user);

    user.setPassword(passwordEncoder.encode(request.getNewPassword()));
    userRepository.save(user);

    // Revoke biometric credentials and invalidate all active sessions after a password change
    biometricService.revokeAllForUser(userId);
    activeSessionManager.clearAllSessions(userId);

    // Clear all login lockout state so the user can log in immediately after reset
    cacheUtil.deleteKey(LOGIN_LOCK_CACHE_PREFIX + userId);
    cacheUtil.deleteKey(LOGIN_COOLOFF_CACHE_PREFIX + userId);
    cacheUtil.deleteKey(LOGIN_WARNED_CACHE_PREFIX + userId);
    cacheUtil.deleteKey(LOGIN_ATTEMPTS_CACHE_PREFIX + userId);

    cacheUtil.deleteKey(sessionCacheKey);
    cacheUtil.deleteKey(verifiedCacheKey);
    cacheUtil.deleteKey(
        AuthHelper.generatePasswordRecoveryOtpCacheKey(request.getSessionReference()));

    return ResetPasswordResponse.builder()
        .message("Password reset successfully")
        .passwordReset(true)
        .build();
  }

  private String toStringValue(Object value) {
    return value == null ? null : String.valueOf(value);
  }
}

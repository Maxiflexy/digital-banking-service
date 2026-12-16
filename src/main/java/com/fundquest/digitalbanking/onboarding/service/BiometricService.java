package com.fundquest.digitalbanking.onboarding.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fundquest.digitalbanking.email.service.EmailService;
import com.fundquest.digitalbanking.exception.AuthenticationException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.entity.UserBiometricCredential;
import com.fundquest.digitalbanking.models.enumeration.UserStatus;
import com.fundquest.digitalbanking.onboarding.dto.request.BiometricLoginRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.DeviceInfo;
import com.fundquest.digitalbanking.onboarding.dto.response.LoginResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.RevokeBiometricResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.SetupBiometricResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.TokenPair;
import com.fundquest.digitalbanking.onboarding.mapper.AuthMapper;
import com.fundquest.digitalbanking.repository.UserBiometricCredentialRepository;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.security.ActiveSessionManager;
import com.fundquest.digitalbanking.util.AuthHelper;
import com.fundquest.digitalbanking.util.BiometricUtil;
import com.fundquest.digitalbanking.util.DeviceHelper;
import com.fundquest.digitalbanking.util.DeviceInfoExtractor;
import com.fundquest.digitalbanking.util.JwtClaims;
import com.fundquest.jwt.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class BiometricService {

  private final UserRepository userRepository;
  private final UserBiometricCredentialRepository biometricCredentialRepository;
  private final JwtService jwtService;
  private final AuthMapper authMapper;
  private final DeviceService deviceService;
  private final EmailService emailService;
  private final BiometricUtil biometricUtil;
  private final ActiveSessionManager activeSessionManager;

  @Value("${fundquest.jwt.access-token-expiration:3600}")
  private int accessTokenExpiration;

  @Value("${fundquest.jwt.refresh-token-expiration:3600}")
  private int refreshTokenExpiration;

  @Transactional
  public SetupBiometricResponse setupBiometric(HttpServletRequest httpRequest) {
    String userId = getCurrentUserId();

    DeviceInfo deviceInfo = DeviceInfoExtractor.extractDeviceInfo(httpRequest);

    if (CLIENT_TYPE_BROWSER.equals(deviceInfo.getClientType())) {
      throw new AuthenticationException(
          MSG_BIOMETRIC_NOT_SUPPORTED_FOR_BROWSER, BIOMETRIC_NOT_SUPPORTED_FOR_BROWSER);
    }

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));

    String deviceFingerprint = DeviceHelper.generateDeviceFingerprint(deviceInfo);

    if (!deviceService.isDeviceVerified(userId, deviceFingerprint)) {
      throw new AuthenticationException(
          MSG_BIOMETRIC_DEVICE_NOT_VERIFIED, BIOMETRIC_DEVICE_NOT_VERIFIED);
    }

    biometricCredentialRepository.disableAllByUserId(userId);

    String biometricToken = UUID.randomUUID().toString();
    String tokenHash = BiometricUtil.hashToken(biometricToken);

    OffsetDateTime expiresAt = OffsetDateTime.now().plusDays(BIOMETRIC_TOKEN_EXPIRY_DAYS);

    UserBiometricCredential credential = new UserBiometricCredential();
    credential.setUserId(userId);
    credential.setDeviceFingerprint(deviceFingerprint);
    credential.setTokenHash(tokenHash);
    credential.setEnabled(true);
    credential.setExpiresAt(expiresAt);
    biometricCredentialRepository.save(credential);

    log.info("Biometric credential set up for userId: {}", userId);

    return SetupBiometricResponse.builder()
        .message(MSG_BIOMETRIC_SETUP_SUCCESS)
        .biometricToken(biometricToken)
        .expiresAt(expiresAt)
        .build();
  }

  @Transactional
  public LoginResponse biometricLogin(
      BiometricLoginRequest request, HttpServletRequest httpRequest) {

    DeviceInfo deviceInfo = DeviceInfoExtractor.extractDeviceInfo(httpRequest);

    if (CLIENT_TYPE_BROWSER.equals(deviceInfo.getClientType())) {
      throw new AuthenticationException(
          MSG_BIOMETRIC_NOT_SUPPORTED_FOR_BROWSER, BIOMETRIC_NOT_SUPPORTED_FOR_BROWSER);
    }

    String tokenHash = BiometricUtil.hashToken(request.getBiometricToken());

    UserBiometricCredential credential =
        biometricCredentialRepository
            .findByTokenHashAndEnabledTrue(tokenHash)
            .orElseThrow(
                () ->
                    new AuthenticationException(
                        MSG_BIOMETRIC_TOKEN_INVALID, BIOMETRIC_TOKEN_INVALID));

    if (credential.getExpiresAt().isBefore(OffsetDateTime.now())) {
      credential.setEnabled(false);
      biometricCredentialRepository.save(credential);
      throw new AuthenticationException(MSG_BIOMETRIC_TOKEN_EXPIRED, BIOMETRIC_TOKEN_EXPIRED);
    }

    String deviceFingerprint = DeviceHelper.generateDeviceFingerprint(deviceInfo);
    if (!credential.getDeviceFingerprint().equals(deviceFingerprint)) {
      log.warn(
          "Biometric login device mismatch for userId: {} — enrolled: {}, request: {}",
          credential.getUserId(),
          credential.getDeviceFingerprint(),
          deviceFingerprint);
      throw new AuthenticationException(MSG_BIOMETRIC_TOKEN_INVALID, BIOMETRIC_TOKEN_INVALID);
    }

    User user =
        userRepository
            .findById(credential.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));

    if (user.getStatus() != UserStatus.ACTIVE) {
      throw new AuthenticationException(MSG_ACCOUNT_INACTIVE, ACCOUNT_INACTIVE);
    }

    credential.setLastUsedAt(OffsetDateTime.now());
    biometricCredentialRepository.save(credential);

    deviceService.updateDeviceLastUsed(user.getId(), deviceFingerprint);

    TokenPair tokens = generateTokenPair(user);
    activeSessionManager.trackSession(
        user.getId(),
        deviceFingerprint,
        tokens.accessToken(),
        tokens.refreshToken(),
        refreshTokenExpiration);

    log.info("Biometric login successful for userId: {}", user.getId());

    if (StringUtils.hasText(user.getEmail())) {
      emailService.sendLoginNotification(
          user.getEmail(),
          AuthHelper.formatLoginTime(OffsetDateTime.now()),
          AuthHelper.buildDeviceInfoString(deviceInfo),
          "Lagos, Nigeria");
    }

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

  @Transactional
  public RevokeBiometricResponse revokeBiometric() {
    String userId = getCurrentUserId();
    biometricCredentialRepository.disableAllByUserId(userId);
    log.info("Biometric credentials revoked for userId: {}", userId);
    return RevokeBiometricResponse.builder()
        .message(MSG_BIOMETRIC_REVOKE_SUCCESS)
        .revoked(true)
        .build();
  }

  /**
   * Revokes all active biometric credentials for a user. Called automatically when the user resets
   * their password.
   */
  @Transactional
  public void revokeAllForUser(String userId) {
    biometricCredentialRepository.disableAllByUserId(userId);
    log.info(
        "All biometric credentials revoked for userId: {} (triggered by password reset)", userId);
  }
}

package com.fundquest.digitalbanking.util;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

import com.fundquest.digitalbanking.exception.AuthenticationException;
import com.fundquest.digitalbanking.models.entity.UserBiometricCredential;
import com.fundquest.digitalbanking.onboarding.dto.request.DeviceInfo;
import com.fundquest.digitalbanking.repository.UserBiometricCredentialRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BiometricUtil {

  private final UserBiometricCredentialRepository biometricCredentialRepository;

  /**
   * Hashes a biometric token using SHA-256. Used when storing and comparing tokens — plaintext is
   * never persisted.
   */
  public static String hashToken(String token) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 algorithm not available", e);
    }
  }

  /**
   * Validates a biometric token against the stored credential for a specific user and device.
   * Rejects browser clients, mismatched user IDs, expired tokens, and fingerprint mismatches.
   *
   * @param biometricToken the plaintext token from the client's secure storage
   * @param expectedUserId the authenticated user's ID — prevents a token being used by another user
   * @param httpRequest used to derive the current device fingerprint
   */
  public void validateBiometricCredential(
      String biometricToken, String expectedUserId, HttpServletRequest httpRequest) {

    DeviceInfo deviceInfo = DeviceInfoExtractor.extractDeviceInfo(httpRequest);

    if (CLIENT_TYPE_BROWSER.equals(deviceInfo.getClientType())) {
      throw new AuthenticationException(
          MSG_BIOMETRIC_NOT_SUPPORTED_FOR_BROWSER, BIOMETRIC_NOT_SUPPORTED_FOR_BROWSER);
    }

    String tokenHash = hashToken(biometricToken);

    UserBiometricCredential credential =
        biometricCredentialRepository
            .findByTokenHashAndEnabledTrue(tokenHash)
            .orElseThrow(
                () ->
                    new AuthenticationException(
                        MSG_BIOMETRIC_TOKEN_INVALID, BIOMETRIC_TOKEN_INVALID));

    if (!credential.getUserId().equals(expectedUserId)) {
      log.warn(
          "Biometric token userId mismatch — token belongs to: {}, caller: {}",
          credential.getUserId(),
          expectedUserId);
      throw new AuthenticationException(MSG_BIOMETRIC_TOKEN_INVALID, BIOMETRIC_TOKEN_INVALID);
    }

    if (credential.getExpiresAt().isBefore(OffsetDateTime.now())) {
      credential.setEnabled(false);
      biometricCredentialRepository.save(credential);
      throw new AuthenticationException(MSG_BIOMETRIC_TOKEN_EXPIRED, BIOMETRIC_TOKEN_EXPIRED);
    }

    String deviceFingerprint = DeviceHelper.generateDeviceFingerprint(deviceInfo);
    if (!credential.getDeviceFingerprint().equals(deviceFingerprint)) {
      log.warn(
          "Biometric credential device mismatch for userId: {} — enrolled: {}, request: {}",
          expectedUserId,
          credential.getDeviceFingerprint(),
          deviceFingerprint);
      throw new AuthenticationException(MSG_BIOMETRIC_TOKEN_INVALID, BIOMETRIC_TOKEN_INVALID);
    }

    credential.setLastUsedAt(OffsetDateTime.now());
    biometricCredentialRepository.save(credential);
    log.info("Biometric credential validated for userId: {}", expectedUserId);
  }
}

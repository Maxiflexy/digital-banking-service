package com.fundquest.digitalbanking.onboarding.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

import com.fundquest.digitalbanking.email.service.EmailService;
import com.fundquest.digitalbanking.exception.RegistrationException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.exception.SessionException;
import com.fundquest.digitalbanking.models.entity.DeviceVerificationSession;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.entity.UserDevice;
import com.fundquest.digitalbanking.models.enumeration.DeviceStatus;
import com.fundquest.digitalbanking.models.enumeration.DeviceVerificationStatus;
import com.fundquest.digitalbanking.models.enumeration.OtpFormat;
import com.fundquest.digitalbanking.onboarding.dto.request.DeviceInfo;
import com.fundquest.digitalbanking.onboarding.dto.request.DeviceVerificationRequest;
import com.fundquest.digitalbanking.repository.DeviceVerificationSessionRepository;
import com.fundquest.digitalbanking.repository.UserDeviceRepository;
import com.fundquest.digitalbanking.sms.service.SmsService;
import com.fundquest.digitalbanking.util.DeviceHelper;
import com.fundquest.digitalbanking.util.RandomCodeGeneratorUtil;
import com.fundquest.digitalbanking.util.RedisCacheUtil;
import com.fundquest.digitalbanking.util.RegistrationHelper;
import com.github.f4b6a3.ulid.UlidCreator;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceService {

  private final UserDeviceRepository deviceRepository;
  private final DeviceVerificationSessionRepository verificationSessionRepository;
  private final RedisCacheUtil cacheUtil;
  private final EmailService emailService;
  private final SmsService smsService;

  public boolean isDeviceVerified(String userId, String deviceFingerprint) {
    return deviceRepository.existsByUserIdAndDeviceFingerprintAndStatus(
        userId, deviceFingerprint, DeviceStatus.VERIFIED);
  }

  @Transactional
  public UserDevice registerDevice(User user, DeviceInfo deviceInfo, boolean isPrimaryDevice) {
    String deviceFingerprint = DeviceHelper.generateDeviceFingerprint(deviceInfo);

    UserDevice existingDevice =
        deviceRepository
            .findByUserIdAndDeviceFingerprint(user.getId(), deviceFingerprint)
            .orElse(null);

    if (existingDevice != null) {
      updateDeviceInfo(existingDevice, deviceInfo);
      existingDevice.setLastUsedAt(OffsetDateTime.now());
      if (isPrimaryDevice) {
        deviceRepository.clearPrimaryDeviceForUser(user.getId());
        existingDevice.setIsPrimaryDevice(true);
        existingDevice.setStatus(DeviceStatus.VERIFIED);
        existingDevice.setVerifiedAt(OffsetDateTime.now());
      }
      return deviceRepository.save(existingDevice);
    }

    UserDevice newDevice = new UserDevice();
    newDevice.setUserId(user.getId());
    newDevice.setDeviceFingerprint(deviceFingerprint);
    updateDeviceInfo(newDevice, deviceInfo);
    newDevice.setStatus(
        isPrimaryDevice ? DeviceStatus.VERIFIED : DeviceStatus.PENDING_VERIFICATION);
    newDevice.setLastUsedAt(OffsetDateTime.now());

    if (isPrimaryDevice) {
      deviceRepository.clearPrimaryDeviceForUser(user.getId());
      newDevice.setIsPrimaryDevice(true);
      newDevice.setVerifiedAt(OffsetDateTime.now());
    }

    log.info("Registered new device for user: {}", user.getId());
    return deviceRepository.save(newDevice);
  }

  @Transactional
  public DeviceVerificationSession createVerificationSession(User user, String deviceFingerprint) {
    String sessionReference = UlidCreator.getMonotonicUlid().toString();

    DeviceVerificationSession session = new DeviceVerificationSession();
    session.setSessionReference(sessionReference);
    session.setUserId(user.getId());
    session.setDeviceFingerprint(deviceFingerprint);
    session.setPhoneNumber(user.getPhoneNumber());
    session.setStatus(DeviceVerificationStatus.PENDING);
    session.setOtpSent(false);
    session.setExpiresAt(OffsetDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES));

    session = verificationSessionRepository.save(session);

    return session;
  }

  @Transactional
  public String initiateDeviceVerification(
      String sessionReference, DeviceVerificationSession session, String userEmail) {
    if (session.getExpiresAt().isBefore(OffsetDateTime.now())) {
      session.setStatus(DeviceVerificationStatus.EXPIRED);
      verificationSessionRepository.save(session);
      throw new SessionException(MSG_SESSION_EXPIRED, SESSION_EXPIRED);
    }

    if (session.getStatus() == DeviceVerificationStatus.VERIFIED) {
      throw new SessionException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);

    String cacheKey = generateDeviceOtpCacheKey(sessionReference);
    cacheUtil.cacheString(cacheKey, otp, OTP_TTL_SECONDS);

    session.setOtpSent(true);
    session.setOtpSentAt(OffsetDateTime.now());
    session.setStatus(DeviceVerificationStatus.OTP_SENT);
    verificationSessionRepository.save(session);

    if (StringUtils.hasText(userEmail)) {
      emailService.sendVerifyOtp(userEmail, otp);
    } else {
      smsService.sendOtp(session.getPhoneNumber(), otp);
    }

    return RegistrationHelper.maskPhoneNumber(session.getPhoneNumber());
  }

  @Transactional
  public UserDevice verifyDevice(DeviceVerificationRequest request) {
    DeviceVerificationSession session =
        verificationSessionRepository
            .findBySessionReference(request.getSessionReference())
            .orElseThrow(() -> new SessionException(MSG_SESSION_EXPIRED, SESSION_EXPIRED));

    if (session.getExpiresAt().isBefore(OffsetDateTime.now())) {
      session.setStatus(DeviceVerificationStatus.EXPIRED);
      verificationSessionRepository.save(session);
      throw new SessionException(MSG_SESSION_EXPIRED, SESSION_EXPIRED);
    }

    if (!session.getOtpSent()) {
      throw new SessionException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    if (session.getStatus() == DeviceVerificationStatus.VERIFIED) {
      throw new SessionException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    String cacheKey = generateDeviceOtpCacheKey(request.getSessionReference());
    String cachedOtp = cacheUtil.getCachedString(cacheKey);

    if (cachedOtp == null || !cachedOtp.equals(request.getVerificationCode())) {
      log.warn(
          "Invalid or expired OTP for device verification: sessionRef={}",
          request.getSessionReference());
      throw new RegistrationException(MSG_INVALID_OTP, INVALID_OTP);
    }

    UserDevice device =
        deviceRepository
            .findByUserIdAndDeviceFingerprint(session.getUserId(), session.getDeviceFingerprint())
            .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));

    device.setStatus(DeviceStatus.VERIFIED);
    device.setVerifiedAt(OffsetDateTime.now());
    device.setLastUsedAt(OffsetDateTime.now());
    deviceRepository.save(device);

    session.setStatus(DeviceVerificationStatus.VERIFIED);
    session.setVerifiedAt(OffsetDateTime.now());
    verificationSessionRepository.save(session);

    cacheUtil.deleteKey(cacheKey);

    return device;
  }

  public DeviceVerificationSession getSessionByReference(String sessionReference) {
    return verificationSessionRepository
        .findBySessionReference(sessionReference)
        .orElseThrow(() -> new SessionException(MSG_SESSION_EXPIRED, SESSION_EXPIRED));
  }

  @Transactional
  public void invalidateAllVerifiedDevices(String userId) {
    deviceRepository.updateStatusForAllDevices(
        userId, DeviceStatus.VERIFIED, DeviceStatus.PENDING_VERIFICATION);
    log.info("Invalidated all verified devices for userId: {}", userId);
  }

  @Transactional
  public UserDevice registerAndVerifyDevice(User user, DeviceInfo deviceInfo) {
    String fingerprint = DeviceHelper.generateDeviceFingerprint(deviceInfo);

    UserDevice device =
        deviceRepository
            .findByUserIdAndDeviceFingerprint(user.getId(), fingerprint)
            .orElseGet(
                () -> {
                  UserDevice d = new UserDevice();
                  d.setUserId(user.getId());
                  d.setDeviceFingerprint(fingerprint);
                  return d;
                });

    updateDeviceInfo(device, deviceInfo);
    device.setStatus(DeviceStatus.VERIFIED);
    device.setLastUsedAt(OffsetDateTime.now());
    if (device.getVerifiedAt() == null) {
      device.setVerifiedAt(OffsetDateTime.now());
    }
    return deviceRepository.save(device);
  }

  @Transactional
  public void updateDeviceLastUsed(String userId, String deviceFingerprint) {
    deviceRepository
        .findByUserIdAndDeviceFingerprint(userId, deviceFingerprint)
        .ifPresent(
            device -> {
              device.setLastUsedAt(OffsetDateTime.now());
              deviceRepository.save(device);
            });
  }

  private void updateDeviceInfo(UserDevice device, DeviceInfo deviceInfo) {
    device.setDeviceId(deviceInfo.getDeviceId());
    device.setDeviceName(DeviceHelper.generateDeviceName(deviceInfo));
    device.setDeviceType(deviceInfo.getDeviceType());
    device.setOsName(deviceInfo.getOsName());
    device.setOsVersion(deviceInfo.getOsVersion());
    device.setBrowserName(deviceInfo.getBrowserName());
    device.setBrowserVersion(deviceInfo.getBrowserVersion());
    device.setUserAgent(deviceInfo.getUserAgent());
    device.setLastUsedIpAddress(deviceInfo.getIpAddress());
  }

  private String generateDeviceOtpCacheKey(String sessionReference) {
    return DEVICE_OTP_PREFIX + sessionReference;
  }
}

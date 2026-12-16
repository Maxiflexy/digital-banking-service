package com.fundquest.digitalbanking.usermanagement.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.models.enumeration.ContactChangeType.EMAIL;
import static com.fundquest.digitalbanking.models.enumeration.ContactChangeType.PHONE;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fundquest.digitalbanking.account.service.AccountClosureService;
import com.fundquest.digitalbanking.account.service.AccountServiceLookup;
import com.fundquest.digitalbanking.account.service.GoalVestProtectionService;
import com.fundquest.digitalbanking.email.service.EmailService;
import com.fundquest.digitalbanking.exception.AuthenticationException;
import com.fundquest.digitalbanking.exception.RateLimitException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.kafka.ContactChangeTopics;
import com.fundquest.digitalbanking.kafka.dto.ContactChangeRequestedEvent;
import com.fundquest.digitalbanking.kafka.outbox.OutboxService;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.entity.UserDevice;
import com.fundquest.digitalbanking.models.entity.UserTier3Identity;
import com.fundquest.digitalbanking.models.enumeration.ContactChannel;
import com.fundquest.digitalbanking.models.enumeration.DeviceStatus;
import com.fundquest.digitalbanking.models.enumeration.OtpFormat;
import com.fundquest.digitalbanking.onboarding.service.PasswordHistoryService;
import com.fundquest.digitalbanking.onboarding.service.PinValidationService;
import com.fundquest.digitalbanking.repository.DeviceLoginHistoryRepository;
import com.fundquest.digitalbanking.repository.RegistrationSessionRepository;
import com.fundquest.digitalbanking.repository.UserAddressRepository;
import com.fundquest.digitalbanking.repository.UserBiometricCredentialRepository;
import com.fundquest.digitalbanking.repository.UserDeviceRepository;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.repository.UserTier3IdentityRepository;
import com.fundquest.digitalbanking.repository.projection.UserAddressProjection;
import com.fundquest.digitalbanking.repository.projection.UserProfileProjection;
import com.fundquest.digitalbanking.security.ActiveSessionManager;
import com.fundquest.digitalbanking.sms.service.SmsService;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccounts;
import com.fundquest.digitalbanking.usermanagement.dto.request.ConfirmChangeEmailRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ConfirmChangePasswordRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ConfirmChangePhoneRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ConfirmChangePinRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ForgotPinConfirmRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ForgotPinResendOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ForgotPinVerifyOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.InitiateChangeEmailRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.InitiateChangePhoneRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.NotificationPreferencesRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ResendChangeEmailOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ResendChangePasswordOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ResendChangePhoneOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.VerifyChangeEmailOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.VerifyChangePasswordOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.VerifyChangePhoneOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.VerifyOldPinRequest;
import com.fundquest.digitalbanking.usermanagement.dto.response.DeviceSessionResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.ForgotPinInitiateResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.ForgotPinVerifyOtpResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.InitiateChangeEmailResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.InitiateChangePasswordResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.InitiateChangePhoneResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.ManageDevicesResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.UserProfileResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.UserProfileResponse.Notifications;
import com.fundquest.digitalbanking.usermanagement.dto.response.VerifyChangeEmailOtpResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.VerifyChangePasswordOtpResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.VerifyChangePhoneOtpResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.VerifyOldPinResponse;
import com.fundquest.digitalbanking.usermanagement.mapper.UserMapper;
import com.fundquest.digitalbanking.util.DeviceHelper;
import com.fundquest.digitalbanking.util.DeviceInfoExtractor;
import com.fundquest.digitalbanking.util.RandomCodeGeneratorUtil;
import com.fundquest.digitalbanking.util.RedisCacheUtil;
import com.fundquest.digitalbanking.util.RegistrationHelper;
import com.github.f4b6a3.ulid.UlidCreator;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

  private final UserRepository userRepository;
  private final AccountServiceLookup accountServiceLookup;
  private final UserAddressRepository userAddressRepository;
  private final UserTier3IdentityRepository tier3IdentityRepository;
  private final UserBiometricCredentialRepository biometricCredentialRepository;
  private final UserDeviceRepository userDeviceRepository;
  private final DeviceLoginHistoryRepository deviceLoginHistoryRepository;
  private final ActiveSessionManager activeSessionManager;
  private final RedisCacheUtil cacheUtil;
  private final SmsService smsService;
  private final PasswordEncoder passwordEncoder;
  private final UserMapper userMapper;
  private final PinValidationService pinValidationService;
  private final EmailService emailService;
  private final PasswordHistoryService passwordHistoryService;
  private final OutboxService outboxService;
  private final ContactChangeRequestService contactChangeRequestService;
  private final RegistrationSessionRepository registrationSessionRepository;
  private final AccountClosureService accountClosureService;
  private final GoalVestProtectionService goalVestProtectionService;

  @Transactional(readOnly = true)
  public UserProfileResponse getUserProfile() {
    String userId = getCurrentUserId();

    User currentUser =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    UserProfileProjection user =
        userRepository
            .findProfileById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    // Users who have only set up email/phone/password have not been onboarded to core banking yet,
    // so they have no accounts. Return the profile without accounts instead of failing.
    ProfileAccounts profileAccounts = ProfileAccounts.empty();
    if (StringUtils.hasText(currentUser.getCbaCustomerCode())) {
      profileAccounts = accountServiceLookup.refresh(currentUser.getCbaCustomerCode());
    }

    UserAddressProjection userAddress =
        userAddressRepository.findAddressProfileByUserId(userId).orElse(null);

    UserTier3Identity tier3Identity = tier3IdentityRepository.findByUserId(userId).orElse(null);

    boolean biometricsEnabled =
        !biometricCredentialRepository.findAllByUserIdAndEnabledTrue(userId).isEmpty();

    return userMapper.toUserProfileResponse(
        user,
        profileAccounts,
        userAddress,
        biometricsEnabled,
        tier3Identity,
        contactChangeRequestService.getLatestByType(userId),
        registrationSessionRepository
            .findFirstByUserIdAndAccountPurposeIsNotNullOrderByCreatedAtDesc(userId)
            .orElse(null),
        accountClosureService.getClosureInfo(profileAccounts.goalVest()),
        accountClosureService.getClosureInfo(profileAccounts.questPay()),
        goalVestProtectionService.getProtectionInfo(profileAccounts.goalVest()));
  }

  @Transactional(readOnly = true)
  public List<DeviceSessionResponse> getActiveDevices(HttpServletRequest httpRequest) {
    String userId = getCurrentUserId();
    String currentFingerprint =
        DeviceHelper.generateDeviceFingerprint(DeviceInfoExtractor.extractDeviceInfo(httpRequest));

    return userDeviceRepository.findByUserIdAndStatus(userId, DeviceStatus.VERIFIED).stream()
        .map(device -> toDeviceSessionResponse(device, currentFingerprint))
        .collect(Collectors.toList());
  }

  @Transactional(readOnly = true)
  public ManageDevicesResponse getManageDevices(HttpServletRequest httpRequest) {
    String userId = getCurrentUserId();
    String currentFingerprint =
        DeviceHelper.generateDeviceFingerprint(DeviceInfoExtractor.extractDeviceInfo(httpRequest));

    List<UserDevice> allDevices = userDeviceRepository.findByUserId(userId);

    UserDevice currentDevice =
        allDevices.stream()
            .filter(d -> d.getDeviceFingerprint().equals(currentFingerprint))
            .findFirst()
            .orElse(null);

    List<UserDevice> otherDevices =
        allDevices.stream()
            .filter(d -> !d.getDeviceFingerprint().equals(currentFingerprint))
            .toList();

    ManageDevicesResponse.CurrentDeviceInfo currentDeviceInfo = null;
    if (currentDevice != null) {
      List<ManageDevicesResponse.LoginHistoryEntry> historyEntries = List.of();
      if (CLIENT_TYPE_MOBILE.equals(currentDevice.getDeviceType())) {
        historyEntries =
            deviceLoginHistoryRepository
                .findTop10ByUserIdAndDeviceFingerprintOrderByLoginAtDesc(userId, currentFingerprint)
                .stream()
                .map(
                    h ->
                        ManageDevicesResponse.LoginHistoryEntry.builder()
                            .ipAddress(h.getIpAddress())
                            .loginAt(h.getLoginAt())
                            .build())
                .collect(Collectors.toList());
      }

      currentDeviceInfo =
          ManageDevicesResponse.CurrentDeviceInfo.builder()
              .deviceId(currentDevice.getId())
              .deviceName(currentDevice.getDeviceName())
              .deviceType(currentDevice.getDeviceType())
              .osName(currentDevice.getOsName())
              .osVersion(currentDevice.getOsVersion())
              .lastUsedIpAddress(currentDevice.getLastUsedIpAddress())
              .lastUsedAt(currentDevice.getLastUsedAt())
              .loginHistory(historyEntries)
              .build();
    }

    List<ManageDevicesResponse.OtherDeviceInfo> otherDeviceInfos =
        otherDevices.stream()
            .map(
                d ->
                    ManageDevicesResponse.OtherDeviceInfo.builder()
                        .deviceId(d.getId())
                        .deviceName(d.getDeviceName())
                        .deviceType(d.getDeviceType())
                        .osName(d.getOsName())
                        .osVersion(d.getOsVersion())
                        .lastUsedIpAddress(d.getLastUsedIpAddress())
                        .lastUsedAt(d.getLastUsedAt())
                        .status(d.getStatus().name())
                        .build())
            .collect(Collectors.toList());

    return ManageDevicesResponse.builder()
        .currentDevice(currentDeviceInfo)
        .otherDevices(otherDeviceInfos)
        .build();
  }

  @Transactional
  public void logoutDevice(String deviceId, String pinAuthToken) {
    String userId = getCurrentUserId();

    pinValidationService.verifyAndConsume(pinAuthToken, userId);

    UserDevice device =
        userDeviceRepository
            .findById(deviceId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_DEVICE_NOT_FOUND, DEVICE_NOT_FOUND));

    if (!device.getUserId().equals(userId)) {
      throw new ResourceNotFoundException(MSG_DEVICE_NOT_FOUND, DEVICE_NOT_FOUND);
    }

    activeSessionManager.clearSession(userId, device.getDeviceFingerprint());
    log.info("Logged out deviceId={} for userId={}", deviceId, userId);
  }

  @Transactional
  public int logoutOtherDevices(HttpServletRequest httpRequest, String pinAuthToken) {
    String userId = getCurrentUserId();

    pinValidationService.verifyAndConsume(pinAuthToken, userId);

    String currentFingerprint =
        DeviceHelper.generateDeviceFingerprint(DeviceInfoExtractor.extractDeviceInfo(httpRequest));

    int cleared = activeSessionManager.clearAllSessionsExcept(userId, currentFingerprint);
    log.info("Terminated {} other session(s) for userId={}", cleared, userId);
    return cleared;
  }

  private DeviceSessionResponse toDeviceSessionResponse(
      UserDevice device, String currentFingerprint) {
    return DeviceSessionResponse.builder()
        .deviceId(device.getId())
        .deviceName(device.getDeviceName())
        .deviceType(device.getDeviceType())
        .osName(device.getOsName())
        .osVersion(device.getOsVersion())
        .browserName(device.getBrowserName())
        .lastUsedIpAddress(device.getLastUsedIpAddress())
        .lastUsedAt(device.getLastUsedAt())
        .isCurrent(device.getDeviceFingerprint().equals(currentFingerprint))
        .build();
  }

  @Transactional
  public InitiateChangePasswordResponse initiateChangePassword() {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    String sessionReference = UlidCreator.getMonotonicUlid().toString();
    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);

    cacheUtil.cacheString(
        CHANGE_PWD_OTP_PREFIX + sessionReference, otp, CHANGE_PWD_OTP_TTL_SECONDS);
    cacheUtil.cacheString(
        CHANGE_PWD_SESSION_PREFIX + sessionReference, userId, CHANGE_PWD_SESSION_TTL_SECONDS);

    smsService.sendOtp(user.getPhoneNumber(), otp);

    log.info("Change password OTP sent for userId={}", userId);

    return InitiateChangePasswordResponse.builder()
        .sessionReference(sessionReference)
        .maskedPhoneNumber(RegistrationHelper.maskPhoneNumber(user.getPhoneNumber()))
        .build();
  }

  @Transactional(readOnly = true)
  public VerifyChangePasswordOtpResponse verifyChangePasswordOtp(
      VerifyChangePasswordOtpRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionUserId =
        cacheUtil.getCachedString(CHANGE_PWD_SESSION_PREFIX + request.getSessionReference());
    if (sessionUserId == null || !sessionUserId.equals(currentUserId)) {
      throw new AuthenticationException(MSG_CHANGE_PWD_SESSION_EXPIRED, CHANGE_PWD_SESSION_EXPIRED);
    }

    String cachedOtp =
        cacheUtil.getCachedString(CHANGE_PWD_OTP_PREFIX + request.getSessionReference());
    if (cachedOtp == null || !cachedOtp.equals(request.getOtp())) {
      throw new AuthenticationException(MSG_CHANGE_PWD_OTP_INVALID, CHANGE_PWD_OTP_INVALID);
    }

    cacheUtil.cacheString(
        CHANGE_PWD_VERIFIED_PREFIX + request.getSessionReference(),
        "VERIFIED",
        CHANGE_PWD_SESSION_TTL_SECONDS);
    cacheUtil.deleteKey(CHANGE_PWD_OTP_PREFIX + request.getSessionReference());

    log.info("Change password OTP verified for userId={}", currentUserId);

    return VerifyChangePasswordOtpResponse.builder()
        .sessionReference(request.getSessionReference())
        .otpVerified(true)
        .build();
  }

  @Transactional
  public void resendChangePasswordOtp(ResendChangePasswordOtpRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionUserId =
        cacheUtil.getCachedString(CHANGE_PWD_SESSION_PREFIX + request.getSessionReference());
    if (sessionUserId == null || !sessionUserId.equals(currentUserId)) {
      throw new AuthenticationException(MSG_CHANGE_PWD_SESSION_EXPIRED, CHANGE_PWD_SESSION_EXPIRED);
    }

    String cooldownKey = CHANGE_PWD_RESEND_COOLDOWN_PREFIX + request.getSessionReference();
    if (cacheUtil.hasKey(cooldownKey)) {
      throw new RateLimitException(MSG_CHANGE_PWD_RESEND_COOLDOWN, CHANGE_PWD_RESEND_COOLDOWN);
    }

    User user =
        userRepository
            .findById(currentUserId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    cacheUtil.deleteKey(CHANGE_PWD_OTP_PREFIX + request.getSessionReference());
    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    cacheUtil.cacheString(
        CHANGE_PWD_OTP_PREFIX + request.getSessionReference(), otp, CHANGE_PWD_OTP_TTL_SECONDS);
    cacheUtil.cacheString(cooldownKey, "1", CHANGE_PWD_RESEND_COOLDOWN_SECONDS);

    smsService.sendOtp(user.getPhoneNumber(), otp);

    log.info("Change password OTP resent for userId={}", currentUserId);
  }

  @Transactional
  public void confirmChangePassword(ConfirmChangePasswordRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionUserId =
        cacheUtil.getCachedString(CHANGE_PWD_SESSION_PREFIX + request.getSessionReference());
    if (sessionUserId == null || !sessionUserId.equals(currentUserId)) {
      throw new AuthenticationException(MSG_CHANGE_PWD_SESSION_EXPIRED, CHANGE_PWD_SESSION_EXPIRED);
    }

    String verified =
        cacheUtil.getCachedString(CHANGE_PWD_VERIFIED_PREFIX + request.getSessionReference());
    if (verified == null || !verified.equals("VERIFIED")) {
      throw new AuthenticationException(
          MSG_CHANGE_PWD_OTP_NOT_VERIFIED, CHANGE_PWD_OTP_NOT_VERIFIED);
    }

    if (!request.getNewPassword().equals(request.getConfirmPassword())) {
      throw new AuthenticationException(
          MSG_CHANGE_PWD_PASSWORDS_DO_NOT_MATCH, CHANGE_PWD_PASSWORDS_DO_NOT_MATCH);
    }

    User user =
        userRepository
            .findById(currentUserId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    passwordHistoryService.checkNotRecentlyUsed(request.getNewPassword(), user);
    passwordHistoryService.recordPasswordChange(user);

    user.setPassword(passwordEncoder.encode(request.getNewPassword()));
    userRepository.save(user);

    biometricCredentialRepository.disableAllByUserId(currentUserId);
    activeSessionManager.clearAllSessions(currentUserId);

    cacheUtil.deleteKey(CHANGE_PWD_SESSION_PREFIX + request.getSessionReference());
    cacheUtil.deleteKey(CHANGE_PWD_VERIFIED_PREFIX + request.getSessionReference());

    log.info("Password changed successfully for userId={}", currentUserId);
  }

  @Transactional
  public VerifyOldPinResponse verifyOldPin(VerifyOldPinRequest request) {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    if (user.getTransactionPin() == null) {
      throw new AuthenticationException(MSG_CHANGE_PIN_NOT_SET, CHANGE_PIN_NOT_SET);
    }

    pinValidationService.verifyPinWithAttemptLimit(
        request.getTransactionPin(),
        user,
        MSG_CHANGE_PIN_INCORRECT_OLD_PIN,
        CHANGE_PIN_INCORRECT_OLD_PIN);

    String sessionReference = UlidCreator.getMonotonicUlid().toString();
    cacheUtil.cacheString(
        CHANGE_PIN_SESSION_PREFIX + sessionReference, userId, CHANGE_PIN_SESSION_TTL_SECONDS);

    log.info("Old PIN verified for change-pin flow, userId={}", userId);

    return VerifyOldPinResponse.builder().sessionReference(sessionReference).build();
  }

  @Transactional
  public void confirmChangePin(ConfirmChangePinRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionUserId =
        cacheUtil.getCachedString(CHANGE_PIN_SESSION_PREFIX + request.getSessionReference());
    if (sessionUserId == null || !sessionUserId.equals(currentUserId)) {
      throw new AuthenticationException(MSG_CHANGE_PIN_SESSION_EXPIRED, CHANGE_PIN_SESSION_EXPIRED);
    }

    if (!request.getNewPin().equals(request.getConfirmPin())) {
      throw new AuthenticationException(
          MSG_CHANGE_PIN_PINS_DO_NOT_MATCH, CHANGE_PIN_PINS_DO_NOT_MATCH);
    }

    User user =
        userRepository
            .findById(currentUserId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    user.setTransactionPin(passwordEncoder.encode(request.getNewPin()));
    userRepository.save(user);

    activeSessionManager.clearAllSessions(currentUserId);
    cacheUtil.deleteKey(CHANGE_PIN_SESSION_PREFIX + request.getSessionReference());
    cacheUtil.deleteKey(PIN_AUTH_TOKEN_CACHE_PREFIX + currentUserId);

    log.info("Transaction PIN changed successfully for userId={}", currentUserId);
  }

  @Transactional
  public ForgotPinInitiateResponse initiateForgotPin() {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    String sessionReference = UlidCreator.getMonotonicUlid().toString();
    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    ContactChannel channel;
    String maskedContact;

    boolean useEmail =
        Boolean.TRUE.equals(user.getEmailAlert())
            && StringUtils.hasText(user.getEmail())
            && Boolean.TRUE.equals(user.getEmailVerified());

    if (useEmail) {
      channel = ContactChannel.EMAIL;
      emailService.sendVerifyOtp(user.getEmail(), otp);
      maskedContact = RegistrationHelper.maskEmail(user.getEmail());
    } else {
      if (!StringUtils.hasText(user.getPhoneNumber())) {
        throw new AuthenticationException(MSG_FORGOT_PIN_NO_CONTACT, FORGOT_PIN_NO_CONTACT);
      }
      channel = ContactChannel.SMS;
      smsService.sendOtp(user.getPhoneNumber(), otp);
      maskedContact = RegistrationHelper.maskPhoneNumber(user.getPhoneNumber());
    }

    cacheUtil.cacheString(
        FORGOT_PIN_OTP_PREFIX + sessionReference, otp, FORGOT_PIN_OTP_TTL_SECONDS);
    // session stores userId::CHANNEL so resend can re-deliver to the correct contact
    cacheUtil.cacheString(
        FORGOT_PIN_SESSION_PREFIX + sessionReference,
        userId + "::" + channel.name(),
        FORGOT_PIN_SESSION_TTL_SECONDS);

    log.info("Forgot PIN OTP sent via {} for userId={}", channel.name(), userId);

    return ForgotPinInitiateResponse.builder()
        .sessionReference(sessionReference)
        .maskedContact(maskedContact)
        .build();
  }

  @Transactional(readOnly = true)
  public ForgotPinVerifyOtpResponse verifyForgotPinOtp(ForgotPinVerifyOtpRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionValue =
        cacheUtil.getCachedString(FORGOT_PIN_SESSION_PREFIX + request.getSessionReference());
    if (sessionValue == null || !sessionValue.startsWith(currentUserId + "::")) {
      throw new AuthenticationException(MSG_FORGOT_PIN_SESSION_EXPIRED, FORGOT_PIN_SESSION_EXPIRED);
    }

    String cachedOtp =
        cacheUtil.getCachedString(FORGOT_PIN_OTP_PREFIX + request.getSessionReference());
    if (cachedOtp == null || !cachedOtp.equals(request.getOtp())) {
      throw new AuthenticationException(MSG_FORGOT_PIN_OTP_INVALID, FORGOT_PIN_OTP_INVALID);
    }

    cacheUtil.cacheString(
        FORGOT_PIN_VERIFIED_PREFIX + request.getSessionReference(),
        "VERIFIED",
        FORGOT_PIN_SESSION_TTL_SECONDS);
    cacheUtil.deleteKey(FORGOT_PIN_OTP_PREFIX + request.getSessionReference());

    log.info("Forgot PIN OTP verified for userId={}", currentUserId);

    return ForgotPinVerifyOtpResponse.builder()
        .sessionReference(request.getSessionReference())
        .otpVerified(true)
        .build();
  }

  @Transactional
  public void resendForgotPinOtp(ForgotPinResendOtpRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionValue =
        cacheUtil.getCachedString(FORGOT_PIN_SESSION_PREFIX + request.getSessionReference());
    if (sessionValue == null || !sessionValue.startsWith(currentUserId + "::")) {
      throw new AuthenticationException(MSG_FORGOT_PIN_SESSION_EXPIRED, FORGOT_PIN_SESSION_EXPIRED);
    }

    String cooldownKey = FORGOT_PIN_RESEND_COOLDOWN_PREFIX + request.getSessionReference();
    if (cacheUtil.hasKey(cooldownKey)) {
      throw new RateLimitException(MSG_FORGOT_PIN_RESEND_COOLDOWN, FORGOT_PIN_RESEND_COOLDOWN);
    }

    ContactChannel channel =
        ContactChannel.valueOf(sessionValue.substring(currentUserId.length() + 2));

    User user =
        userRepository
            .findById(currentUserId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    cacheUtil.deleteKey(FORGOT_PIN_OTP_PREFIX + request.getSessionReference());
    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    cacheUtil.cacheString(
        FORGOT_PIN_OTP_PREFIX + request.getSessionReference(), otp, FORGOT_PIN_OTP_TTL_SECONDS);
    cacheUtil.cacheString(cooldownKey, "1", FORGOT_PIN_RESEND_COOLDOWN_SECONDS);

    if (channel == ContactChannel.EMAIL) {
      emailService.sendVerifyOtp(user.getEmail(), otp);
    } else {
      smsService.sendOtp(user.getPhoneNumber(), otp);
    }

    log.info("Forgot PIN OTP resent via {} for userId={}", channel.name(), currentUserId);
  }

  @Transactional
  public void confirmForgotPin(ForgotPinConfirmRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionValue =
        cacheUtil.getCachedString(FORGOT_PIN_SESSION_PREFIX + request.getSessionReference());
    if (sessionValue == null || !sessionValue.startsWith(currentUserId + "::")) {
      throw new AuthenticationException(MSG_FORGOT_PIN_SESSION_EXPIRED, FORGOT_PIN_SESSION_EXPIRED);
    }

    String verified =
        cacheUtil.getCachedString(FORGOT_PIN_VERIFIED_PREFIX + request.getSessionReference());
    if (verified == null || !verified.equals("VERIFIED")) {
      throw new AuthenticationException(
          MSG_FORGOT_PIN_OTP_NOT_VERIFIED, FORGOT_PIN_OTP_NOT_VERIFIED);
    }

    if (!request.getNewPin().equals(request.getConfirmPin())) {
      throw new AuthenticationException(
          MSG_FORGOT_PIN_PINS_DO_NOT_MATCH, FORGOT_PIN_PINS_DO_NOT_MATCH);
    }

    User user =
        userRepository
            .findById(currentUserId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    user.setTransactionPin(passwordEncoder.encode(request.getNewPin()));
    userRepository.save(user);

    activeSessionManager.clearAllSessions(currentUserId);
    cacheUtil.deleteKey(PIN_AUTH_TOKEN_CACHE_PREFIX + currentUserId);

    cacheUtil.deleteKey(FORGOT_PIN_SESSION_PREFIX + request.getSessionReference());
    cacheUtil.deleteKey(FORGOT_PIN_VERIFIED_PREFIX + request.getSessionReference());

    log.info("Transaction PIN reset successfully for userId={}", currentUserId);
  }

  @Transactional
  public InitiateChangeEmailResponse initiateChangeEmail(InitiateChangeEmailRequest request) {
    String userId = getCurrentUserId();
    String newEmail = request.getNewEmail().trim().toLowerCase();

    contactChangeRequestService.assertNoPending(userId, EMAIL);

    if (userRepository.existsByEmailAndEmailVerifiedTrueAndIdNot(newEmail, userId)) {
      throw new AuthenticationException(MSG_CHANGE_EMAIL_ALREADY_TAKEN, CHANGE_EMAIL_ALREADY_TAKEN);
    }

    String sessionReference = UlidCreator.getMonotonicUlid().toString();
    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);

    cacheUtil.cacheString(
        CHANGE_EMAIL_OTP_PREFIX + sessionReference, otp, CHANGE_EMAIL_OTP_TTL_SECONDS);
    cacheUtil.cacheString(
        CHANGE_EMAIL_SESSION_PREFIX + sessionReference,
        userId + "::" + newEmail,
        CHANGE_EMAIL_SESSION_TTL_SECONDS);

    emailService.sendVerifyOtp(newEmail, otp);

    log.info("Change email OTP sent to new address for userId={}", userId);

    return InitiateChangeEmailResponse.builder()
        .sessionReference(sessionReference)
        .maskedEmail(RegistrationHelper.maskEmail(newEmail))
        .build();
  }

  @Transactional(readOnly = true)
  public VerifyChangeEmailOtpResponse verifyChangeEmailOtp(VerifyChangeEmailOtpRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionValue =
        cacheUtil.getCachedString(CHANGE_EMAIL_SESSION_PREFIX + request.getSessionReference());
    if (sessionValue == null || !sessionValue.startsWith(currentUserId + "::")) {
      throw new AuthenticationException(
          MSG_CHANGE_EMAIL_SESSION_EXPIRED, CHANGE_EMAIL_SESSION_EXPIRED);
    }

    String cachedOtp =
        cacheUtil.getCachedString(CHANGE_EMAIL_OTP_PREFIX + request.getSessionReference());
    if (cachedOtp == null || !cachedOtp.equals(request.getOtp())) {
      throw new AuthenticationException(MSG_CHANGE_EMAIL_OTP_INVALID, CHANGE_EMAIL_OTP_INVALID);
    }

    cacheUtil.cacheString(
        CHANGE_EMAIL_VERIFIED_PREFIX + request.getSessionReference(),
        "VERIFIED",
        CHANGE_EMAIL_SESSION_TTL_SECONDS);
    cacheUtil.deleteKey(CHANGE_EMAIL_OTP_PREFIX + request.getSessionReference());

    log.info("Change email OTP verified for userId={}", currentUserId);

    return VerifyChangeEmailOtpResponse.builder()
        .sessionReference(request.getSessionReference())
        .otpVerified(true)
        .build();
  }

  @Transactional
  public void resendChangeEmailOtp(ResendChangeEmailOtpRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionValue =
        cacheUtil.getCachedString(CHANGE_EMAIL_SESSION_PREFIX + request.getSessionReference());
    if (sessionValue == null || !sessionValue.startsWith(currentUserId + "::")) {
      throw new AuthenticationException(
          MSG_CHANGE_EMAIL_SESSION_EXPIRED, CHANGE_EMAIL_SESSION_EXPIRED);
    }

    String cooldownKey = CHANGE_EMAIL_RESEND_COOLDOWN_PREFIX + request.getSessionReference();
    if (cacheUtil.hasKey(cooldownKey)) {
      throw new RateLimitException(MSG_CHANGE_EMAIL_RESEND_COOLDOWN, CHANGE_EMAIL_RESEND_COOLDOWN);
    }

    String newEmail = sessionValue.substring(currentUserId.length() + 2);
    cacheUtil.deleteKey(CHANGE_EMAIL_OTP_PREFIX + request.getSessionReference());
    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    cacheUtil.cacheString(
        CHANGE_EMAIL_OTP_PREFIX + request.getSessionReference(), otp, CHANGE_EMAIL_OTP_TTL_SECONDS);
    cacheUtil.cacheString(cooldownKey, "1", CHANGE_EMAIL_RESEND_COOLDOWN_SECONDS);

    emailService.sendVerifyOtp(newEmail, otp);

    log.info("Change email OTP resent for userId={}", currentUserId);
  }

  @Transactional
  public void confirmChangeEmail(ConfirmChangeEmailRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionValue =
        cacheUtil.getCachedString(CHANGE_EMAIL_SESSION_PREFIX + request.getSessionReference());
    if (sessionValue == null || !sessionValue.startsWith(currentUserId + "::")) {
      throw new AuthenticationException(
          MSG_CHANGE_EMAIL_SESSION_EXPIRED, CHANGE_EMAIL_SESSION_EXPIRED);
    }

    String verified =
        cacheUtil.getCachedString(CHANGE_EMAIL_VERIFIED_PREFIX + request.getSessionReference());
    if (verified == null || !verified.equals("VERIFIED")) {
      throw new AuthenticationException(
          MSG_CHANGE_EMAIL_OTP_NOT_VERIFIED, CHANGE_EMAIL_OTP_NOT_VERIFIED);
    }

    pinValidationService.verifyAndConsume(request.getPinAuthToken(), currentUserId);

    String newEmail = sessionValue.substring(currentUserId.length() + 2);

    if (userRepository.existsByEmailAndEmailVerifiedTrueAndIdNot(newEmail, currentUserId)) {
      throw new AuthenticationException(MSG_CHANGE_EMAIL_ALREADY_TAKEN, CHANGE_EMAIL_ALREADY_TAKEN);
    }

    User user =
        userRepository
            .findById(currentUserId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    String emailRequestId =
        contactChangeRequestService.createPending(currentUserId, EMAIL, newEmail);

    outboxService.publish(
        ContactChangeTopics.EMAIL_CHANGE_REQUESTED,
        ContactChangeRequestedEvent.builder()
            .requestId(emailRequestId)
            .userId(currentUserId)
            .changeType("EMAIL")
            .currentValue(user.getEmail())
            .newValue(newEmail)
            .requestedAt(java.time.Instant.now().toString())
            .build());

    cacheUtil.deleteKey(CHANGE_EMAIL_SESSION_PREFIX + request.getSessionReference());
    cacheUtil.deleteKey(CHANGE_EMAIL_VERIFIED_PREFIX + request.getSessionReference());

    log.info("Email change request published for userId={}", currentUserId);
  }

  @Transactional
  public void applyApprovedEmailChange(String userId, String rawEmail) {
    String newEmail = rawEmail.trim().toLowerCase();
    if (userRepository.existsByEmailAndEmailVerifiedTrueAndIdNot(newEmail, userId)) {
      throw new AuthenticationException(MSG_CHANGE_EMAIL_ALREADY_TAKEN, CHANGE_EMAIL_ALREADY_TAKEN);
    }
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));
    userRepository.clearUnverifiedEmailClaims(newEmail, userId);
    user.setEmail(newEmail);
    user.setEmailVerified(true);
    userRepository.save(user);
    contactChangeRequestService.markApproved(userId, EMAIL);
    log.info("Approved email change applied for userId={}", userId);
  }

  @Transactional
  public InitiateChangePhoneResponse initiateChangePhone(InitiateChangePhoneRequest request) {
    String userId = getCurrentUserId();
    contactChangeRequestService.assertNoPending(userId, PHONE);

    String newPhone = RegistrationHelper.normalizePhoneNumber(request.getNewPhoneNumber());
    if (!RegistrationHelper.isValidPhoneNumber(newPhone)) {
      throw new AuthenticationException(MSG_INVALID_PHONE_NUMBER, INVALID_PHONE_NUMBER);
    }

    if (userRepository.existsByPhoneNumber(newPhone)) {
      throw new AuthenticationException(MSG_CHANGE_PHONE_NUMBER_TAKEN, CHANGE_PHONE_NUMBER_TAKEN);
    }

    String sessionReference = UlidCreator.getMonotonicUlid().toString();
    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);

    cacheUtil.cacheString(
        CHANGE_PHONE_OTP_PREFIX + sessionReference, otp, CHANGE_PHONE_OTP_TTL_SECONDS);
    cacheUtil.cacheString(
        CHANGE_PHONE_SESSION_PREFIX + sessionReference,
        userId + "::" + newPhone,
        CHANGE_PHONE_SESSION_TTL_SECONDS);

    smsService.sendOtp(newPhone, otp);

    log.info("Change phone OTP sent to new number for userId={}", userId);

    return InitiateChangePhoneResponse.builder()
        .sessionReference(sessionReference)
        .maskedPhoneNumber(RegistrationHelper.maskPhoneNumber(newPhone))
        .build();
  }

  @Transactional(readOnly = true)
  public VerifyChangePhoneOtpResponse verifyChangePhoneOtp(VerifyChangePhoneOtpRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionValue =
        cacheUtil.getCachedString(CHANGE_PHONE_SESSION_PREFIX + request.getSessionReference());
    if (sessionValue == null || !sessionValue.startsWith(currentUserId + "::")) {
      throw new AuthenticationException(
          MSG_CHANGE_PHONE_SESSION_EXPIRED, CHANGE_PHONE_SESSION_EXPIRED);
    }

    String cachedOtp =
        cacheUtil.getCachedString(CHANGE_PHONE_OTP_PREFIX + request.getSessionReference());
    if (cachedOtp == null || !cachedOtp.equals(request.getOtp())) {
      throw new AuthenticationException(MSG_CHANGE_PHONE_OTP_INVALID, CHANGE_PHONE_OTP_INVALID);
    }

    cacheUtil.cacheString(
        CHANGE_PHONE_VERIFIED_PREFIX + request.getSessionReference(),
        "VERIFIED",
        CHANGE_PHONE_SESSION_TTL_SECONDS);
    cacheUtil.deleteKey(CHANGE_PHONE_OTP_PREFIX + request.getSessionReference());

    log.info("Change phone OTP verified for userId={}", currentUserId);

    return VerifyChangePhoneOtpResponse.builder()
        .sessionReference(request.getSessionReference())
        .otpVerified(true)
        .build();
  }

  @Transactional
  public void resendChangePhoneOtp(ResendChangePhoneOtpRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionValue =
        cacheUtil.getCachedString(CHANGE_PHONE_SESSION_PREFIX + request.getSessionReference());
    if (sessionValue == null || !sessionValue.startsWith(currentUserId + "::")) {
      throw new AuthenticationException(
          MSG_CHANGE_PHONE_SESSION_EXPIRED, CHANGE_PHONE_SESSION_EXPIRED);
    }

    String cooldownKey = CHANGE_PHONE_RESEND_COOLDOWN_PREFIX + request.getSessionReference();
    if (cacheUtil.hasKey(cooldownKey)) {
      throw new RateLimitException(MSG_CHANGE_PHONE_RESEND_COOLDOWN, CHANGE_PHONE_RESEND_COOLDOWN);
    }

    String newPhone = sessionValue.substring(currentUserId.length() + 2);
    cacheUtil.deleteKey(CHANGE_PHONE_OTP_PREFIX + request.getSessionReference());
    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    cacheUtil.cacheString(
        CHANGE_PHONE_OTP_PREFIX + request.getSessionReference(), otp, CHANGE_PHONE_OTP_TTL_SECONDS);
    cacheUtil.cacheString(cooldownKey, "1", CHANGE_PHONE_RESEND_COOLDOWN_SECONDS);

    smsService.sendOtp(newPhone, otp);

    log.info("Change phone OTP resent for userId={}", currentUserId);
  }

  @Transactional
  public void confirmChangePhone(ConfirmChangePhoneRequest request) {
    String currentUserId = getCurrentUserId();

    String sessionValue =
        cacheUtil.getCachedString(CHANGE_PHONE_SESSION_PREFIX + request.getSessionReference());
    if (sessionValue == null || !sessionValue.startsWith(currentUserId + "::")) {
      throw new AuthenticationException(
          MSG_CHANGE_PHONE_SESSION_EXPIRED, CHANGE_PHONE_SESSION_EXPIRED);
    }

    String verified =
        cacheUtil.getCachedString(CHANGE_PHONE_VERIFIED_PREFIX + request.getSessionReference());
    if (verified == null || !verified.equals("VERIFIED")) {
      throw new AuthenticationException(
          MSG_CHANGE_PHONE_OTP_NOT_VERIFIED, CHANGE_PHONE_OTP_NOT_VERIFIED);
    }

    pinValidationService.verifyAndConsume(request.getPinAuthToken(), currentUserId);

    String newPhone = sessionValue.substring(currentUserId.length() + 2);

    // Re-check availability at commit time in case another request raced in
    if (userRepository.existsByPhoneNumber(newPhone)) {
      throw new AuthenticationException(MSG_CHANGE_PHONE_NUMBER_TAKEN, CHANGE_PHONE_NUMBER_TAKEN);
    }

    User user =
        userRepository
            .findById(currentUserId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    String phoneRequestId =
        contactChangeRequestService.createPending(currentUserId, PHONE, newPhone);

    outboxService.publish(
        ContactChangeTopics.PHONE_CHANGE_REQUESTED,
        ContactChangeRequestedEvent.builder()
            .requestId(phoneRequestId)
            .userId(currentUserId)
            .changeType("PHONE")
            .currentValue(user.getPhoneNumber())
            .newValue(newPhone)
            .requestedAt(java.time.Instant.now().toString())
            .build());

    cacheUtil.deleteKey(CHANGE_PHONE_SESSION_PREFIX + request.getSessionReference());
    cacheUtil.deleteKey(CHANGE_PHONE_VERIFIED_PREFIX + request.getSessionReference());

    log.info("Phone change request published for userId={}", currentUserId);
  }

  @Transactional
  public void applyApprovedPhoneChange(String userId, String newPhone) {
    if (userRepository.existsByPhoneNumber(newPhone)) {
      throw new AuthenticationException(MSG_CHANGE_PHONE_NUMBER_TAKEN, CHANGE_PHONE_NUMBER_TAKEN);
    }
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));
    user.setPhoneNumber(newPhone);
    userRepository.save(user);
    contactChangeRequestService.markApproved(userId, PHONE);
    log.info("Approved phone change applied for userId={}", userId);
  }

  @Transactional
  public Notifications updateNotificationPreferences(NotificationPreferencesRequest request) {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    user.setSmsAlert(request.getSmsAlert());
    user.setEmailAlert(request.getEmailAlert());
    userRepository.save(user);

    log.info(
        "Notification preferences updated for userId={}: smsAlert={}, emailAlert={}",
        userId,
        request.getSmsAlert(),
        request.getEmailAlert());

    return Notifications.builder()
        .smsAlert(user.getSmsAlert())
        .emailAlert(user.getEmailAlert())
        .build();
  }
}

package com.fundquest.digitalbanking.onboarding.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.kafka.topic.FundquestTopics.ACCOUNT_CREATION_REQUESTED;
import static com.fundquest.kafka.topic.FundquestTopics.CUSTOMER_ONBOARDED;

import com.fundquest.digitalbanking.email.service.EmailService;
import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.exception.RateLimitException;
import com.fundquest.digitalbanking.exception.RegistrationException;
import com.fundquest.digitalbanking.kafka.dto.CustomerOnboardedEvent;
import com.fundquest.digitalbanking.kafka.dto.GoalVestAccountRequestedEvent;
import com.fundquest.digitalbanking.kafka.dto.QuestPayAccountRequestedEvent;
import com.fundquest.digitalbanking.kafka.outbox.OutboxService;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.enumeration.AccountPurpose;
import com.fundquest.digitalbanking.models.enumeration.AccountTier;
import com.fundquest.digitalbanking.models.enumeration.AccountType;
import com.fundquest.digitalbanking.models.enumeration.OtpFormat;
import com.fundquest.digitalbanking.onboarding.dto.request.BackofficeAccountPurposeRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.BackofficePasswordSetupRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.BackofficeTransactionPinRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.DeviceInfo;
import com.fundquest.digitalbanking.onboarding.dto.response.BackofficeOnboardingResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.LoginResponse;
import com.fundquest.digitalbanking.onboarding.mapper.RegistrationMapper;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.sms.service.SmsService;
import com.fundquest.digitalbanking.util.DeviceInfoExtractor;
import com.fundquest.digitalbanking.util.RandomCodeGeneratorUtil;
import com.fundquest.digitalbanking.util.RedisCacheUtil;
import com.fundquest.digitalbanking.util.RegistrationHelper;
import com.fundquest.digitalbanking.util.SecurityUtil;
import com.github.f4b6a3.ulid.UlidCreator;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Onboarding for customers created by backoffice. They already have a CBA customer and are tier 3,
 * so there is no identity verification: email and OTP, then password (which signs them in), PIN and
 * account purpose.
 */
@Service
@RequiredArgsConstructor
public class BackofficeOnboardingService {

  private final UserRepository userRepository;
  private final RedisCacheUtil cacheUtil;
  private final PasswordEncoder passwordEncoder;
  private final SmsService smsService;
  private final EmailService emailService;
  private final DeviceService deviceService;
  private final OutboxService outboxService;
  private final AuthService authService;
  private final RegistrationMapper registrationMapper;

  public BackofficeOnboardingResponse start(String email) {
    User user =
        userRepository
            .findByEmail(email.trim().toLowerCase())
            .filter(User::isAwaitingBackofficeOnboarding)
            .orElseThrow(
                () ->
                    new RegistrationException(
                        MSG_BACKOFFICE_ACTIVATION_UNAVAILABLE, BACKOFFICE_ACTIVATION_UNAVAILABLE));

    String sessionReference = UlidCreator.getMonotonicUlid().toString();
    cacheUtil.cacheString(
        sessionKey(sessionReference), user.getId(), BACKOFFICE_ONBOARDING_SESSION_TTL_SECONDS);
    sendOtp(sessionReference, user);

    return otpSentResponse(sessionReference, user);
  }

  public BackofficeOnboardingResponse resendOtp(String sessionReference) {
    User user = requireSessionUser(sessionReference);
    sendOtp(sessionReference, user);
    return otpSentResponse(sessionReference, user);
  }

  @Transactional
  public BackofficeOnboardingResponse verifyOtp(String sessionReference, String otp) {
    User user = requireSessionUser(sessionReference);

    Long attempts =
        cacheUtil.incrementAndExpire(
            attemptsKey(sessionReference), BACKOFFICE_ONBOARDING_SESSION_TTL_SECONDS);
    if (attempts != null && attempts > MAX_BACKOFFICE_ONBOARDING_OTP_ATTEMPTS) {
      cacheUtil.deleteKey(sessionKey(sessionReference));
      throw new RegistrationException(MSG_SESSION_EXPIRED, SESSION_EXPIRED);
    }

    String cachedOtp = cacheUtil.getCachedString(otpKey(sessionReference));
    if (cachedOtp == null || !cachedOtp.equals(otp)) {
      throw new RegistrationException(MSG_INVALID_OTP, INVALID_OTP);
    }
    cacheUtil.deleteKey(otpKey(sessionReference));
    cacheUtil.cacheString(
        verifiedKey(sessionReference), "VERIFIED", BACKOFFICE_ONBOARDING_SESSION_TTL_SECONDS);

    user.setPhoneVerified(true);
    if (StringUtils.hasText(user.getEmail())) {
      user.setEmailVerified(true);
      userRepository.clearUnverifiedEmailClaims(user.getEmail(), user.getId());
    }
    userRepository.save(user);

    return BackofficeOnboardingResponse.builder()
        .sessionReference(sessionReference)
        .nextStep(STEP_PASSWORD_SETUP)
        .build();
  }

  @Transactional
  public BackofficeOnboardingResponse setupPassword(
      BackofficePasswordSetupRequest request, HttpServletRequest httpRequest) {
    String sessionReference = request.getSessionReference();
    User user = requireSessionUser(sessionReference);
    if (!cacheUtil.hasKey(verifiedKey(sessionReference))) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    user.setPassword(passwordEncoder.encode(request.getPassword()));
    userRepository.save(user);

    cacheUtil.deleteKey(sessionKey(sessionReference));
    cacheUtil.deleteKey(verifiedKey(sessionReference));

    LoginResponse session = authService.startSession(user, httpRequest);
    return BackofficeOnboardingResponse.builder()
        .accessToken(session.getAccessToken())
        .tokenType(session.getTokenType())
        .expiresIn(session.getExpiresIn())
        .refreshToken(session.getRefreshToken())
        .refreshTokenExpiresIn(session.getRefreshTokenExpiresIn())
        .nextStep(session.getNextStep())
        .build();
  }

  @Transactional
  public BackofficeOnboardingResponse setupTransactionPin(BackofficeTransactionPinRequest request) {
    User user = requireCurrentUser();
    if (user.getTransactionPin() != null) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    user.setTransactionPin(passwordEncoder.encode(request.getTransactionPin()));
    userRepository.save(user);

    return BackofficeOnboardingResponse.builder().nextStep(STEP_ACCOUNT_PURPOSE).build();
  }

  /** Last step. The account is opened asynchronously, so no account details are returned. */
  @Transactional
  public BackofficeOnboardingResponse submitAccountPurpose(
      BackofficeAccountPurposeRequest request, HttpServletRequest httpRequest) {
    User user = requireCurrentUser();
    if (user.getTransactionPin() == null) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }
    if (request.getPurpose() == AccountPurpose.OTHER
        && !StringUtils.hasText(request.getOtherDescription())) {
      throw new BadRequestException(MSG_ACCOUNT_PURPOSE_REQUIRED, INVALID_REQUEST);
    }

    // Account service ignores a repeat request for an account backoffice already opened
    requestAccount(user, request);

    user.setOnboardingComplete(true);
    userRepository.save(user);

    DeviceInfo deviceInfo = DeviceInfoExtractor.extractDeviceInfo(httpRequest);
    deviceService.registerDevice(user, deviceInfo, true);

    CustomerOnboardedEvent onboarded =
        registrationMapper.toCustomerOnboardedEvent(user, deviceInfo);
    onboarded.setTierLevel(AccountTier.TIER_3.name());
    outboxService.publish(CUSTOMER_ONBOARDED, onboarded);

    return BackofficeOnboardingResponse.builder()
        .nextStep(STEP_DASHBOARD)
        .onboardingComplete(true)
        .build();
  }

  private void requestAccount(User user, BackofficeAccountPurposeRequest request) {
    AccountType accountType = request.getPurpose().toAccountType();
    Object event =
        accountType == AccountType.GOAL_VEST
            ? GoalVestAccountRequestedEvent.builder()
                .userId(user.getId())
                .cbaCustomerId(user.getCbaCustomerId())
                .cbaCustomerCode(user.getCbaCustomerCode())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .middleName(user.getMiddleName())
                .phoneNumber(user.getPhoneNumber())
                .accountType(accountType.name())
                .tier(AccountTier.TIER_3.name())
                .accountName((user.getFirstName() + " " + user.getLastName()).trim().toUpperCase())
                .accountProtection(false)
                .build()
            : QuestPayAccountRequestedEvent.builder()
                .userId(user.getId())
                .cbaCustomerId(user.getCbaCustomerId())
                .cbaCustomerCode(user.getCbaCustomerCode())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .middleName(user.getMiddleName())
                .phoneNumber(user.getPhoneNumber())
                .accountType(accountType.name())
                .tier(AccountTier.TIER_3.name())
                .build();
    outboxService.publish(ACCOUNT_CREATION_REQUESTED, event);
  }

  private User requireCurrentUser() {
    return userRepository
        .findById(SecurityUtil.getCurrentUserId())
        .filter(User::isAwaitingBackofficeOnboarding)
        .orElseThrow(
            () ->
                new RegistrationException(
                    MSG_ONBOARDING_ALREADY_COMPLETE, ONBOARDING_ALREADY_COMPLETE));
  }

  private User requireSessionUser(String sessionReference) {
    String userId = cacheUtil.getCachedString(sessionKey(sessionReference));
    if (userId == null) {
      throw new RegistrationException(MSG_SESSION_EXPIRED, SESSION_EXPIRED);
    }
    return userRepository
        .findById(userId)
        .filter(User::isAwaitingBackofficeOnboarding)
        .orElseThrow(() -> new RegistrationException(MSG_SESSION_EXPIRED, SESSION_EXPIRED));
  }

  private void sendOtp(String sessionReference, User user) {
    // Counted per user, so starting new sessions does not reset the limit
    Long sendCount =
        cacheUtil.incrementAndExpire(
            OTP_RESEND_COUNT_PREFIX + "backoffice:" + user.getId(), OTP_RESEND_COUNTER_TTL_SECONDS);
    if (sendCount != null && sendCount > MAX_OTP_RESENDS_PER_SESSION) {
      throw new RateLimitException(MSG_OTP_RESEND_LIMIT_REACHED, OTP_RESEND_LIMIT_REACHED);
    }

    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    cacheUtil.cacheString(otpKey(sessionReference), otp, OTP_TTL_SECONDS);
    smsService.sendOtp(user.getPhoneNumber(), otp);
    if (StringUtils.hasText(user.getEmail())) {
      emailService.sendVerifyOtp(user.getEmail(), otp);
    }
  }

  private BackofficeOnboardingResponse otpSentResponse(String sessionReference, User user) {
    return BackofficeOnboardingResponse.builder()
        .sessionReference(sessionReference)
        .maskedEmail(RegistrationHelper.maskEmail(user.getEmail()))
        .maskedPhoneNumber(RegistrationHelper.maskPhoneNumber(user.getPhoneNumber()))
        .nextStep(STEP_OTP_VERIFICATION)
        .build();
  }

  private String sessionKey(String sessionReference) {
    return BACKOFFICE_ONBOARDING_SESSION_PREFIX + sessionReference;
  }

  private String otpKey(String sessionReference) {
    return BACKOFFICE_ONBOARDING_SESSION_PREFIX + "otp:" + sessionReference;
  }

  private String attemptsKey(String sessionReference) {
    return BACKOFFICE_ONBOARDING_SESSION_PREFIX + "attempts:" + sessionReference;
  }

  private String verifiedKey(String sessionReference) {
    return BACKOFFICE_ONBOARDING_SESSION_PREFIX + "verified:" + sessionReference;
  }
}

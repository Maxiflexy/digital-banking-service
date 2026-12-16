package com.fundquest.digitalbanking.onboarding.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.kafka.topic.FundquestTopics.ACCOUNT_CREATION_REQUESTED;
import static com.fundquest.kafka.topic.FundquestTopics.ACCOUNT_OPENING_CONSENT_RECORDED;
import static com.fundquest.kafka.topic.FundquestTopics.CUSTOMER_ONBOARDED;
import static com.fundquest.kafka.topic.FundquestTopics.EXISTING_CUSTOMER_ACCOUNT_REQUESTED;
import static com.fundquest.kafka.topic.FundquestTopics.IDENTITY_CONSENT_RECORDED;

import com.fundquest.digitalbanking.email.service.EmailService;
import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.exception.IdentityVerificationException;
import com.fundquest.digitalbanking.exception.RateLimitException;
import com.fundquest.digitalbanking.exception.RegistrationException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.gateway.RetailAccountServiceGateway;
import com.fundquest.digitalbanking.identityverification.dto.response.IdentityVerificationResponse;
import com.fundquest.digitalbanking.identityverification.service.IdentityVerificationService;
import com.fundquest.digitalbanking.kafka.dto.AccountOpeningConsentRecordedEvent;
import com.fundquest.digitalbanking.kafka.dto.IdentityConsentRecordedEvent;
import com.fundquest.digitalbanking.kafka.outbox.OutboxService;
import com.fundquest.digitalbanking.models.entity.RegistrationSession;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.enumeration.AccountPurpose;
import com.fundquest.digitalbanking.models.enumeration.IdentityType;
import com.fundquest.digitalbanking.models.enumeration.OtpFormat;
import com.fundquest.digitalbanking.models.enumeration.RegistrationStep;
import com.fundquest.digitalbanking.onboarding.dto.request.*;
import com.fundquest.digitalbanking.onboarding.dto.response.AccountCreationResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.AccountPurposeResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.DashboardAccessResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.EmailCaptureResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.EmailOtpVerificationResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.ExistingCustomerAccountCreationResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.ExistingCustomerOtpVerificationResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.ExistingCustomerPasswordSetupResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.ExistingCustomerResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.IdentityConfirmationResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.OnboardingIdentityVerificationResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.OtpVerificationResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.PasswordSetupResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.PhoneNumberResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.ResendExistingCustomerOtpResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.ResendOtpResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.ResumeOnboardingResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.SelfieVerificationResponse;
import com.fundquest.digitalbanking.onboarding.mapper.RegistrationMapper;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.sms.service.SmsService;
import com.fundquest.digitalbanking.util.DeviceInfoExtractor;
import com.fundquest.digitalbanking.util.JwtClaims;
import com.fundquest.digitalbanking.util.RandomCodeGeneratorUtil;
import com.fundquest.digitalbanking.util.RedisCacheUtil;
import com.fundquest.digitalbanking.util.RegistrationHelper;
import com.fundquest.digitalbanking.util.SecurityUtil;
import com.fundquest.jwt.service.JwtService;
import com.middleware.cba.client.CbaMiddlewareClient;
import com.middleware.cba.client.generated.model.CreateCustomerApiResponse;
import com.middleware.cba.client.generated.model.CustomerListApiResponse;
import com.middleware.cba.client.generated.model.CustomerResponse;
import feign.FeignException;
import feign.codec.DecodeException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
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
public class RegistrationService {

  private static final String CBA_IDENTITY_RESTART_REQUIRED = "CBA_IDENTITY_RESTART_REQUIRED %s";
  private static final String MSG_CBA_IDENTITY_RESTART_REQUIRED =
      "CBA identity is missing or inconsistent. " + "Restart" + " existing customer onboarding.";
  private static final String MSG_CBA_IDENTITY_RECONCILIATION_REQUIRED =
      "CBA identity requires managed "
          + "reconciliation before onboarding can continue. Contact support.";

  private final UserRepository userRepository;
  private final RegistrationSessionService sessionService;
  private final RedisCacheUtil cacheUtil;
  private final IdentityVerificationService identityVerificationService;
  private final RegistrationMapper mapper;
  private final JwtService jwtService;
  private final DeviceService deviceService;
  private final PasswordEncoder passwordEncoder;
  private final EmailService emailService;
  private final SmsService smsService;
  private final RetailAccountServiceGateway retailAccountServiceGateway;
  private final CbaMiddlewareClient cbaMiddlewareClient;
  private final OutboxService outboxService;

  @Value("${app.login-link:https://app.fundquestnigeria.com/login}")
  private String loginLink;

  @Transactional
  public PhoneNumberResponse initiateRegistration(PhoneNumberRequest request) {
    String phoneNumber = RegistrationHelper.normalizePhoneNumber(request.getPhoneNumber());
    String localPhone = "0" + phoneNumber.substring(PHONE_NUMBER_PREFIX.length());

    Optional<PhoneNumberResponse> cbaConflict = resolveCbaPhoneConflict(phoneNumber, localPhone);
    if (cbaConflict.isPresent()) return cbaConflict.get();

    Optional<PhoneNumberResponse> localConflict = resolveLocalUserConflict(phoneNumber);
    if (localConflict.isPresent()) return localConflict.get();

    RegistrationSession session = sessionService.createSession(phoneNumber);
    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    String cacheKey = RegistrationHelper.generateOtpCacheKey(session.getSessionReference());
    cacheUtil.cacheString(cacheKey, otp, OTP_TTL_SECONDS);
    smsService.sendOtp(phoneNumber, otp);

    return PhoneNumberResponse.builder()
        .sessionReference(session.getSessionReference())
        .message("OTP sent successfully to " + RegistrationHelper.maskPhoneNumber(phoneNumber))
        .userAlreadyExists(false)
        .build();
  }

  private Optional<PhoneNumberResponse> resolveCbaPhoneConflict(
      String phoneNumber, String localPhone) {
    try {
      CustomerListApiResponse cbaLookup = cbaMiddlewareClient.getCustomersByPhone(phoneNumber);
      return Optional.ofNullable(cbaLookup)
          .map(CustomerListApiResponse::getData)
          .filter(data -> !data.isEmpty())
          .map(List::getFirst)
          .filter(c -> StringUtils.hasText(c.getCustomerCode()))
          .map(c -> buildCbaConflictResponse(phoneNumber));
    } catch (Exception e) {
      log.warn("CBA phone lookup failed during registration check, proceeding: {}", e.getMessage());
      return Optional.empty();
    }
  }

  private PhoneNumberResponse buildCbaConflictResponse(String phoneNumber) {
    boolean alreadyOnboarded =
        userRepository
            .findByPhoneNumber(phoneNumber)
            .map(User::getOnboardingComplete)
            .orElse(false);
    return alreadyOnboarded
        ? PhoneNumberResponse.builder()
            .message(MSG_ACCOUNT_ALREADY_ONBOARDED)
            .cbaCustomerExists(true)
            .redirectTo(REDIRECT_LOGIN)
            .build()
        : PhoneNumberResponse.builder()
            .message(MSG_CBA_CUSTOMER_EXISTS)
            .cbaCustomerExists(true)
            .redirectTo(REDIRECT_EXISTING_CUSTOMER_SIGNUP)
            .build();
  }

  private Optional<PhoneNumberResponse> resolveLocalUserConflict(String phoneNumber) {
    return userRepository
        .findByPhoneNumber(phoneNumber)
        .map(
            existingUser -> {
              rejectPendingBackofficeCustomer(existingUser);
              if (existingUser.getOnboardingComplete()) {
                throw new RegistrationException(
                    MSG_PHONE_NUMBER_ALREADY_EXISTS, PHONE_NUMBER_ALREADY_EXISTS);
              }
              RegistrationStep resumeStep = determineResumeStep(existingUser);
              RegistrationSession session =
                  sessionService.createResumeSession(phoneNumber, existingUser.getId(), resumeStep);
              return PhoneNumberResponse.builder()
                  .sessionReference(session.getSessionReference())
                  .message(
                      "Registration already in progress. Resuming from "
                          + resumeStep.name().replace("_", " "))
                  .userAlreadyExists(true)
                  .resumeStep(resumeStep.name())
                  .build();
            });
  }

  @Transactional
  public OtpVerificationResponse verifyOtp(OtpVerificationRequest request) {
    sessionService.validateAndProgressStep(
        request.getSessionReference(), RegistrationStep.OTP_VERIFICATION);

    String cacheKey = RegistrationHelper.generateOtpCacheKey(request.getSessionReference());
    String cachedOtp = cacheUtil.getCachedString(cacheKey);

    if (cachedOtp == null || !cachedOtp.equals(request.getOtp())) {
      throw new RegistrationException(MSG_INVALID_OTP, INVALID_OTP);
    }

    sessionService.markOtpVerified(request.getSessionReference());
    cacheUtil.deleteKey(cacheKey);

    return OtpVerificationResponse.builder()
        .sessionReference(request.getSessionReference())
        .message("Phone number verified successfully")
        .nextStep("ACCOUNT_PURPOSE")
        .build();
  }

  @Transactional
  public AccountPurposeResponse submitAccountPurpose(AccountPurposeRequest request) {
    sessionService.validateAndProgressStep(
        request.getSessionReference(), RegistrationStep.ACCOUNT_PURPOSE);

    if (request.getPurpose() == AccountPurpose.OTHER
        && (request.getOtherDescription() == null || request.getOtherDescription().isBlank())) {
      throw new BadRequestException("Please specify the purpose of your account", INVALID_REQUEST);
    }

    sessionService.markAccountPurposeSet(
        request.getSessionReference(),
        request.getPurpose(),
        request.getOtherDescription() != null ? request.getOtherDescription().trim() : null);

    return AccountPurposeResponse.builder()
        .sessionReference(request.getSessionReference())
        .message("Account purpose saved")
        .nextStep("PASSWORD_SETUP")
        .build();
  }

  @Transactional
  public ResendOtpResponse resendOtp(ResendOtpRequest request) {
    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (session.getCurrentStep() != RegistrationStep.PHONE_NUMBER_ENTRY
        && session.getCurrentStep() != RegistrationStep.OTP_VERIFICATION) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    String resendCountKey = OTP_RESEND_COUNT_PREFIX + request.getSessionReference();
    Long sendCount = cacheUtil.incrementAndExpire(resendCountKey, OTP_RESEND_COUNTER_TTL_SECONDS);
    if (sendCount != null && sendCount > MAX_OTP_RESENDS_PER_SESSION) {
      throw new RateLimitException(MSG_OTP_RESEND_LIMIT_REACHED, OTP_RESEND_LIMIT_REACHED);
    }

    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    String cacheKey = RegistrationHelper.generateOtpCacheKey(request.getSessionReference());
    cacheUtil.cacheString(cacheKey, otp, OTP_TTL_SECONDS);

    switch (request.getDeliveryMethod()) {
      case SMS -> smsService.sendOtp(session.getPhoneNumber(), otp);
      case WHATSAPP -> log.info("OTP resent via WhatsApp to {}: {}", session.getPhoneNumber(), otp);
      case VOICE_CALL ->
          log.info("OTP resent via Voice Call to {}: {}", session.getPhoneNumber(), otp);
    }

    return ResendOtpResponse.builder()
        .sessionReference(request.getSessionReference())
        .message("OTP resent successfully")
        .deliveryMethod(request.getDeliveryMethod().name())
        .maskedPhoneNumber(RegistrationHelper.maskPhoneNumber(session.getPhoneNumber()))
        .build();
  }

  @Transactional
  public PasswordSetupResponse setupPassword(PasswordSetupRequest request) {
    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (!session.canProceedToStep(RegistrationStep.PASSWORD_SETUP)) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    User partialUser = new User();
    partialUser.setPhoneNumber(session.getPhoneNumber());
    partialUser.setPassword(passwordEncoder.encode(request.getPassword()));
    partialUser.setPhoneVerified(true);
    partialUser.setOnboardingComplete(false);
    partialUser = userRepository.save(partialUser);

    sessionService.markPasswordSet(request.getSessionReference(), partialUser.getId());

    return PasswordSetupResponse.builder()
        .sessionReference(request.getSessionReference())
        .message("Password set successfully")
        .nextStep("DASHBOARD_ACCESS_DECISION")
        .canAccessDashboard(true)
        .build();
  }

  @Transactional
  public DashboardAccessResponse handleDashboardAccess(
      DashboardAccessRequest request, HttpServletRequest httpRequest) {

    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (!session.canAccessDashboard()) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    User user =
        userRepository
            .findById(session.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));

    if (request.getContinueOnboarding()) {
      return DashboardAccessResponse.builder()
          .sessionReference(request.getSessionReference())
          .userId(user.getId())
          .phoneNumber(user.getPhoneNumber())
          .message("Continue with identity verification")
          .accessToken(null)
          .tokenType(null)
          .onboardingComplete(false)
          .build();
    } else {
      sessionService.markDashboardAccessGranted(request.getSessionReference());

      DeviceInfo deviceInfo = DeviceInfoExtractor.extractDeviceInfo(httpRequest);
      outboxService.publish(CUSTOMER_ONBOARDED, mapper.toCustomerOnboardedEvent(user, deviceInfo));

      deviceService.registerDevice(user, deviceInfo, true);

      String accessToken = generateAccessToken(user);

      return DashboardAccessResponse.builder()
          .sessionReference(request.getSessionReference())
          .userId(user.getId())
          .phoneNumber(user.getPhoneNumber())
          .message("Dashboard access granted. Complete verification to unlock all features.")
          .accessToken(accessToken)
          .tokenType("Bearer")
          .onboardingComplete(false)
          .build();
    }
  }

  @Transactional
  public EmailCaptureResponse captureEmail(EmailCaptureRequest request) {
    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (!session.canProceedToStep(RegistrationStep.EMAIL_CAPTURE)) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    String email = request.getEmail().trim().toLowerCase();

    // Only reject if a verified account already owns this email — unverified claims don't count
    if (userRepository.existsByEmailAndEmailVerifiedTrue(email)) {
      throw new RegistrationException(MSG_EMAIL_ALREADY_EXISTS, EMAIL_ALREADY_EXISTS);
    }

    User user =
        userRepository
            .findById(session.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));

    // If the user is changing their email, clear the old verified flag
    if (user.getEmail() != null && !user.getEmail().equals(email)) {
      user.setEmailVerified(false);
    }
    user.setEmail(email);
    userRepository.save(user);

    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    String cacheKey = EMAIL_OTP_CACHE_PREFIX + request.getSessionReference();
    cacheUtil.cacheString(cacheKey, otp, OTP_TTL_SECONDS);

    sessionService.markEmailCaptured(request.getSessionReference());

    emailService.sendVerifyOtp(email, otp);
    log.info("Email OTP generated for session {}: {}", request.getSessionReference(), otp);

    return EmailCaptureResponse.builder()
        .sessionReference(request.getSessionReference())
        .message(MSG_EMAIL_OTP_SENT)
        .maskedEmail(RegistrationHelper.maskEmail(email))
        .build();
  }

  @Transactional
  public EmailOtpVerificationResponse verifyEmailOtp(EmailOtpVerificationRequest request) {
    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (!session.canProceedToStep(RegistrationStep.EMAIL_OTP_VERIFICATION)) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    String cacheKey = EMAIL_OTP_CACHE_PREFIX + request.getSessionReference();

    // Fetch user and check email availability BEFORE validating the OTP.
    // This ensures that even if a user has a valid OTP, they cannot verify an email
    // that has already been claimed and verified by another account.
    User user =
        userRepository
            .findById(session.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));

    if (!StringUtils.hasText(user.getEmail())) {
      cacheUtil.deleteKey(cacheKey);
      throw new RegistrationException(MSG_EMAIL_CLAIMED_BY_ANOTHER, EMAIL_CLAIMED_BY_ANOTHER);
    }

    if (userRepository.existsByEmailAndEmailVerifiedTrueAndIdNot(user.getEmail(), user.getId())) {
      user.setEmail(null);
      userRepository.save(user);
      cacheUtil.deleteKey(cacheKey);
      throw new RegistrationException(MSG_EMAIL_CLAIMED_BY_ANOTHER, EMAIL_CLAIMED_BY_ANOTHER);
    }

    // Email is still available — now validate the OTP
    String cachedOtp = cacheUtil.getCachedString(cacheKey);
    if (cachedOtp == null || !cachedOtp.equals(request.getOtp())) {
      throw new RegistrationException(MSG_INVALID_OTP, INVALID_OTP);
    }

    user.setEmailVerified(true);
    userRepository.save(user);

    // First to verify wins — clear any other unverified claims on this email
    userRepository.clearUnverifiedEmailClaims(user.getEmail(), user.getId());

    cacheUtil.deleteKey(cacheKey);
    sessionService.markEmailOtpVerified(request.getSessionReference());

    return EmailOtpVerificationResponse.builder()
        .sessionReference(request.getSessionReference())
        .message(MSG_EMAIL_OTP_VERIFIED)
        .nextStep("IDENTITY_VERIFICATION")
        .build();
  }

  @Transactional
  public EmailCaptureResponse resendEmailOtp(ResendEmailOtpRequest request) {
    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (!session.canProceedToStep(RegistrationStep.EMAIL_OTP_VERIFICATION)) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    String resendCountKey = OTP_RESEND_COUNT_PREFIX + "email:" + request.getSessionReference();
    Long sendCount = cacheUtil.incrementAndExpire(resendCountKey, OTP_RESEND_COUNTER_TTL_SECONDS);
    if (sendCount != null && sendCount > MAX_OTP_RESENDS_PER_SESSION) {
      throw new RateLimitException(MSG_OTP_RESEND_LIMIT_REACHED, OTP_RESEND_LIMIT_REACHED);
    }

    User user =
        userRepository
            .findById(session.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));

    if (!StringUtils.hasText(user.getEmail())) {
      throw new RegistrationException(MSG_EMAIL_NOT_CAPTURED, EMAIL_NOT_CAPTURED);
    }

    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    String cacheKey = EMAIL_OTP_CACHE_PREFIX + request.getSessionReference();
    cacheUtil.cacheString(cacheKey, otp, OTP_TTL_SECONDS);

    emailService.sendVerifyOtp(user.getEmail(), otp);
    log.info("Email OTP resent for session {}: {}", request.getSessionReference(), otp);

    return EmailCaptureResponse.builder()
        .sessionReference(request.getSessionReference())
        .message(MSG_EMAIL_OTP_RESENT)
        .maskedEmail(RegistrationHelper.maskEmail(user.getEmail()))
        .build();
  }

  @Transactional
  public OnboardingIdentityVerificationResponse verifyIdentity(
      IdentityVerificationRequest request) {

    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (!session.canProceedToStep(RegistrationStep.IDENTITY_VERIFICATION)) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    IdentityType identityType = request.getIdentityType();
    String identityNumber = request.getIdentityNumber();

    if (identityType == IdentityType.BVN) {
      if (userRepository.existsByBvn(identityNumber)) {
        throw new IdentityVerificationException(MSG_BVN_ALREADY_EXISTS, BVN_ALREADY_EXISTS);
      }

      IdentityVerificationResponse bvnResponse =
          identityVerificationService.verifyBvn(identityNumber);

      IdentityVerificationResponse.BvnDetails bvnData = bvnResponse.getData().getBvnData();
      checkForDuplicateUser(
          bvnData.getFirstName(), bvnData.getLastName(), bvnData.getDateOfBirth());

      String cacheKey =
          RegistrationHelper.generateIdentityDataCacheKey(
              request.getSessionReference(), identityType);
      cacheUtil.cacheObject(cacheKey, bvnData, BVN_DATA_TTL_SECONDS);

      sessionService.markIdentityVerified(
          request.getSessionReference(), identityNumber, identityType);

      return mapper.toOnboardingIdentityVerificationResponse(
          request.getSessionReference(), identityType, bvnData);

    } else {
      if (userRepository.existsByNin(identityNumber)) {
        throw new RegistrationException(MSG_USER_ALREADY_EXISTS, USER_ALREADY_EXISTS);
      }

      IdentityVerificationResponse ninResponse =
          identityVerificationService.verifyNin(identityNumber);

      IdentityVerificationResponse.NinDetails ninData = ninResponse.getData().getNinData();
      checkForDuplicateUser(
          ninData.getFirstName(), ninData.getLastName(), ninData.getDateOfBirth());

      String cacheKey =
          RegistrationHelper.generateIdentityDataCacheKey(
              request.getSessionReference(), identityType);
      cacheUtil.cacheObject(cacheKey, ninData, BVN_DATA_TTL_SECONDS);

      log.debug(
          "verifyIdentity - sessionReference: {}, identityType: {}, cacheKey: {}",
          request.getSessionReference(),
          identityType,
          cacheKey);

      sessionService.markIdentityVerified(
          request.getSessionReference(), identityNumber, identityType);

      return mapper.toOnboardingIdentityVerificationResponse(
          request.getSessionReference(), identityType, ninData);
    }
  }

  @Transactional
  public IdentityConfirmationResponse confirmIdentity(IdentityConfirmationRequest request) {
    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (!session.canProceedToStep(RegistrationStep.IDENTITY_CONFIRMATION)) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    if (!request.getConfirmed()) {
      String cacheKey =
          RegistrationHelper.generateIdentityDataCacheKey(
              request.getSessionReference(), session.getIdentityType());
      cacheUtil.deleteKey(cacheKey);

      sessionService.resetToIdentityVerification(request.getSessionReference());

      return IdentityConfirmationResponse.builder()
          .sessionReference(request.getSessionReference())
          .message("Identity details rejected. Please verify your identity again.")
          .nextStep("IDENTITY_VERIFICATION")
          .build();
    }

    String cacheKey =
        RegistrationHelper.generateIdentityDataCacheKey(
            request.getSessionReference(), session.getIdentityType());

    Object cachedData;
    if (session.getIdentityType() == IdentityType.BVN) {
      cachedData =
          cacheUtil.getCachedObject(cacheKey, IdentityVerificationResponse.BvnDetails.class);
    } else {
      cachedData =
          cacheUtil.getCachedObject(cacheKey, IdentityVerificationResponse.NinDetails.class);
    }
    if (cachedData == null) {
      throw new IdentityVerificationException(MSG_IDENTITY_NOT_CONFIRMED, IDENTITY_NOT_CONFIRMED);
    }

    sessionService.markIdentityConfirmed(request.getSessionReference());

    return IdentityConfirmationResponse.builder()
        .sessionReference(request.getSessionReference())
        .message(MSG_IDENTITY_CONFIRMED)
        .nextStep("SELFIE_VERIFICATION")
        .build();
  }

  public SelfieVerificationResponse verifySelfie(SelfieVerificationRequest request) {
    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (!session.canProceedToStep(RegistrationStep.SELFIE_VERIFICATION)) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    String cacheKey =
        RegistrationHelper.generateIdentityDataCacheKey(
            request.getSessionReference(), session.getIdentityType());

    // Verify selfie
    boolean verified;
    if (session.getIdentityType() == IdentityType.BVN) {
      verified =
          identityVerificationService.verifySelfieWithBvn(
              request.getSelfieBase64(), session.getBvn());
    } else {
      verified =
          identityVerificationService.verifySelfieWithNin(
              request.getSelfieBase64(), session.getNin());
    }

    if (!verified) {
      throw new IdentityVerificationException(
          MSG_SELFIE_VERIFICATION_FAILED, SELFIE_VERIFICATION_FAILED);
    }

    sessionService.markSelfieVerified(request.getSessionReference());

    // Populate identity details and create account
    User user =
        userRepository
            .findById(session.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));

    // Populate user with identity details from cache
    if (session.getIdentityType() == IdentityType.BVN) {
      IdentityVerificationResponse.BvnDetails bvnDetails =
          cacheUtil.getCachedObject(cacheKey, IdentityVerificationResponse.BvnDetails.class);
      if (bvnDetails == null) {
        throw new IdentityVerificationException(MSG_IDENTITY_NOT_CONFIRMED, IDENTITY_NOT_CONFIRMED);
      }
      mapper.updateUserWithIdentityDetails(user, bvnDetails, session);
    } else {
      IdentityVerificationResponse.NinDetails ninDetails =
          cacheUtil.getCachedObject(cacheKey, IdentityVerificationResponse.NinDetails.class);
      if (ninDetails == null) {
        throw new IdentityVerificationException(MSG_IDENTITY_NOT_CONFIRMED, IDENTITY_NOT_CONFIRMED);
      }
      mapper.updateUserWithIdentityDetails(user, ninDetails, session);
    }

    user = userRepository.save(user);

    CustomerResponse cbaCustomer = createCbaCustomer(user);
    user.setCbaCustomerId(cbaCustomer.getCustomerId());
    user.setCbaCustomerCode(cbaCustomer.getCustomerCode());
    user = userRepository.save(user);

    outboxService.publish(
        ACCOUNT_CREATION_REQUESTED,
        mapper.toAccountCreationRequestedEvent(user, cbaCustomer, session.resolveAccountType()));

    cacheUtil.deleteKey(cacheKey);

    String accessToken = generateAccessToken(user);

    return mapper.toSelfieVerificationResponse(request.getSessionReference(), user, accessToken);
  }

  @Transactional
  public AccountCreationResponse setupTransactionPin(
      TransactionPinSetupRequest request, HttpServletRequest httpRequest) {

    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (!session.canProceedToStep(RegistrationStep.TRANSACTION_PIN_SETUP)) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    User user =
        userRepository
            .findById(session.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));

    user.setTransactionPin(passwordEncoder.encode(request.getTransactionPin()));
    sessionService.markTransactionPinSet(request.getSessionReference());

    user.setOnboardingComplete(true);
    user = userRepository.save(user);

    DeviceInfo deviceInfo = DeviceInfoExtractor.extractDeviceInfo(httpRequest);
    outboxService.publish(CUSTOMER_ONBOARDED, mapper.toCustomerOnboardedEvent(user, deviceInfo));

    deviceService.registerDevice(user, deviceInfo, true);

    if (StringUtils.hasText(user.getEmail())) {
      String fullName =
          ((user.getFirstName() != null ? user.getFirstName() : "")
                  + " "
                  + (user.getLastName() != null ? user.getLastName() : ""))
              .trim();
      emailService.sendGeneralWelcomeEmail(user.getEmail(), fullName, loginLink);
    }

    sessionService.completeSession(request.getSessionReference());

    String accessToken = generateAccessToken(user);

    return mapper.toAccountCreationResponse(user, accessToken, request.getSessionReference());
  }

  @Transactional
  public ResumeOnboardingResponse resumeOnboarding(HttpServletRequest httpRequest) {
    String userId = SecurityUtil.getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));

    if (user.getOnboardingComplete()) {
      throw new RegistrationException(MSG_ONBOARDING_ALREADY_COMPLETE, ONBOARDING_ALREADY_COMPLETE);
    }

    rejectPendingBackofficeCustomer(user);

    if (!user.getPhoneVerified()) {
      throw new RegistrationException(MSG_ONBOARDING_NOT_STARTED, ONBOARDING_NOT_STARTED);
    }

    RegistrationStep resumeStep = determineResumeStep(user);

    RegistrationSession session =
        sessionService.createResumeSession(user.getPhoneNumber(), userId, resumeStep);

    return ResumeOnboardingResponse.builder()
        .sessionReference(session.getSessionReference())
        .resumeStep(resumeStep.name())
        .message("Onboarding resumed. Continue from " + resumeStep.name().replace("_", " "))
        .build();
  }

  private void rejectPendingBackofficeCustomer(User user) {
    if (user.isAwaitingBackofficeOnboarding()) {
      throw new RegistrationException(
          MSG_BACKOFFICE_ONBOARDING_PENDING, BACKOFFICE_ONBOARDING_PENDING);
    }
  }

  private RegistrationStep determineResumeStep(User user) {

    // Identity details populated but no transaction PIN
    if (user.getFirstName() != null && user.getTransactionPin() == null) {
      return RegistrationStep.TRANSACTION_PIN_SETUP;
    }

    // Email verified — resume at identity verification
    if (Boolean.TRUE.equals(user.getEmailVerified())) {
      return RegistrationStep.IDENTITY_VERIFICATION;
    }

    // Email captured but OTP not yet verified
    if (user.getEmail() != null) {
      return RegistrationStep.EMAIL_OTP_VERIFICATION;
    }

    // Email not captured yet
    return RegistrationStep.EMAIL_CAPTURE;
  }

  private CustomerResponse createCbaCustomer(User user) {
    String lookupIdentifier = user.getBvn() != null ? user.getBvn() : user.getNin();
    String identifierType = user.getBvn() != null ? "BVN" : "NIN";
    if (lookupIdentifier != null) {
      try {
        CustomerListApiResponse bvnResponse =
            cbaMiddlewareClient.getCustomersByBvn(lookupIdentifier);
        log.debug(
            "CBA getCustomersByBvn ({}) response for userId {}: status={}, dataSize={}",
            identifierType,
            user.getId(),
            bvnResponse != null ? bvnResponse.getStatus() : null,
            bvnResponse != null && bvnResponse.getData() != null
                ? bvnResponse.getData().size()
                : null);
        if (bvnResponse != null
            && "SUCCESS".equalsIgnoreCase(bvnResponse.getStatus())
            && bvnResponse.getData() != null
            && !bvnResponse.getData().isEmpty()) {
          CustomerResponse existing = bvnResponse.getData().getFirst();
          if (!hasValidCbaCustomerIdentity(existing)) {
            log.warn(
                "CBA getCustomersByBvn ({}) returned customer with null customerId for userId {}, "
                    + "customerCode: {} — will create new",
                identifierType,
                user.getId(),
                existing.getCustomerCode());
            return retryBvnLookupAfterConflict(user, lookupIdentifier, identifierType);
          } else {
            log.info(
                "CBA customer found by {} — userId: {}, cbaCustomerId: {}, customerCode: {}",
                identifierType,
                user.getId(),
                existing.getCustomerId(),
                existing.getCustomerCode());
            return existing;
          }
        } else {
          log.info(
              "CBA customer not found by {} for userId {}, status: {} — will create new",
              identifierType,
              user.getId(),
              bvnResponse != null ? bvnResponse.getStatus() : "null response");
        }
      } catch (FeignException.NotFound e) {
        log.info(
            "CBA customer not found by {} (404) for userId {} — will create new",
            identifierType,
            user.getId());
      } catch (DecodeException e) {
        log.info(
            "CBA customer not found by {} for userId {} (middleware returned no-customer format) — will "
                + "create new",
            identifierType,
            user.getId());
      } catch (FeignException e) {
        log.error(
            "CBA getCustomersByBvn ({}) failed for userId {}: httpStatus={}, body={}",
            identifierType,
            user.getId(),
            e.status(),
            e.contentUTF8());
        throw new RegistrationException(
            MSG_CBA_CUSTOMER_CREATION_FAILED, CBA_CUSTOMER_CREATION_FAILED);
      } catch (Exception e) {
        log.error(
            "CBA getCustomersByBvn ({}) unexpected error for userId {}: {}",
            identifierType,
            user.getId(),
            e.getMessage(),
            e);
        throw new RegistrationException(
            MSG_CBA_CUSTOMER_CREATION_FAILED, CBA_CUSTOMER_CREATION_FAILED);
      }
    }

    CreateCustomerApiResponse response;
    try {
      response = cbaMiddlewareClient.createCustomer(mapper.toCreateCustomerRequest(user));
    } catch (FeignException.Conflict e) {
      // CBA already has a customer with this BVN/NIN/email/phone — the earlier BVN search
      // returned "not found" from a stale cache entry. Retry the lookup live to get their IDs.
      log.warn(
          "CBA createCustomer 409 for userId {} — body: {} — retrying customer lookup",
          user.getId(),
          e.contentUTF8());
      if (lookupIdentifier == null) {
        log.error("Cannot retry lookup for userId {} — no BVN/NIN available", user.getId());
        throw new RegistrationException(
            MSG_CBA_CUSTOMER_CREATION_FAILED, CBA_CUSTOMER_CREATION_FAILED);
      }
      return retryBvnLookupAfterConflict(user, lookupIdentifier, identifierType);
    } catch (Exception e) {
      log.error("CBA createCustomer failed for userId {}: {}", user.getId(), e.getMessage());
      if (lookupIdentifier != null) {
        return retryBvnLookupAfterConflict(user, lookupIdentifier, identifierType);
      }
      throw new RegistrationException(
          MSG_CBA_CUSTOMER_CREATION_FAILED, CBA_CUSTOMER_CREATION_FAILED);
    }

    if (response != null
        && "SUCCESS".equalsIgnoreCase(response.getStatus())
        && hasValidCbaCustomerIdentity(response.getData())) {
      log.info(
          "CBA customer created — userId: {}, cbaCustomerId: {}, customerCode: {}",
          user.getId(),
          response.getData().getCustomerId(),
          response.getData().getCustomerCode());

      return response.getData();
    }

    if (response == null || response.getData() == null) {
      log.error("CBA createCustomer returned empty response for userId {}", user.getId());
    }

    if (lookupIdentifier != null) {
      return retryBvnLookupAfterConflict(user, lookupIdentifier, identifierType);
    }
    throw new RegistrationException(MSG_CBA_CUSTOMER_CREATION_FAILED, CBA_CUSTOMER_CREATION_FAILED);
  }

  private CustomerResponse retryBvnLookupAfterConflict(
      User user, String lookupIdentifier, String identifierType) {
    CustomerResponse existing =
        firstCustomerWithId(
            () -> cbaMiddlewareClient.getCustomersByBvnNoCache(lookupIdentifier, "true"),
            identifierType,
            user);
    if (existing == null && user.getPhoneNumber() != null) {
      existing =
          firstCustomerWithId(
              () -> cbaMiddlewareClient.getCustomersByPhone(user.getPhoneNumber()), "phone", user);
    }
    if (existing != null) {
      log.info(
          "CBA customer recovered after 409 — userId: {}, cbaCustomerId: {}, customerCode: {}",
          user.getId(),
          existing.getCustomerId(),
          existing.getCustomerCode());
      return existing;
    }
    log.error(
        "CBA 409 for userId {} but no existing customer found by {} or phone",
        user.getId(),
        identifierType);
    throw new RegistrationException(MSG_CBA_CUSTOMER_CREATION_FAILED, CBA_CUSTOMER_CREATION_FAILED);
  }

  /** Runs a CBA customer lookup; "not found" (empty or undecodable response) returns null. */
  private CustomerResponse firstCustomerWithId(
      Supplier<CustomerListApiResponse> lookup, String lookupType, User user) {
    try {
      CustomerListApiResponse response = lookup.get();
      if (response != null
          && "SUCCESS".equalsIgnoreCase(response.getStatus())
          && response.getData() != null
          && !response.getData().isEmpty()
          && hasValidCbaCustomerIdentity(response.getData().getFirst())) {
        return response.getData().getFirst();
      }
    } catch (DecodeException e) {
      log.info("CBA {} lookup for userId {} found no customer", lookupType, user.getId());
    } catch (Exception e) {
      log.error("CBA {} lookup failed for userId {}: {}", lookupType, user.getId(), e.getMessage());
    }
    return null;
  }

  private boolean hasValidCbaCustomerIdentity(CustomerResponse customer) {

    if (customer == null || customer.getCustomerId() == null || customer.getCustomerId() <= 0) {
      return false;
    }

    String customerCode = customer.getCustomerCode();
    return StringUtils.hasText(customerCode) && customerCode.equals(customerCode.strip());
  }

  private void checkForDuplicateUser(String firstName, String lastName, LocalDate dateOfBirth) {
    if (firstName == null || lastName == null || dateOfBirth == null) {
      log.warn("Incomplete identity details - skipping duplicate check");
      return;
    }

    boolean duplicateExists =
        userRepository.existsByFirstNameAndLastNameAndDateOfBirth(firstName, lastName, dateOfBirth);

    if (duplicateExists) {
      log.warn(
          "Duplicate user detected - firstName: {}, lastName: {}, DOB: {}",
          firstName,
          lastName,
          dateOfBirth);
      throw new RegistrationException(MSG_USER_ALREADY_EXISTS, USER_ALREADY_EXISTS);
    }
  }

  public ExistingCustomerResponse verifyExistingCustomer(ExistingCustomerRequest request) {
    MiddlewareCustomerResponse customerResponse;
    try {
      customerResponse =
          retailAccountServiceGateway.getCustomerByAccountNumber(request.getAccountNumber());
    } catch (Exception e) {
      log.error(
          "Failed to fetch customer from external service for account {}: {}",
          request.getAccountNumber(),
          e.getMessage());

      throw new RegistrationException(MSG_EXISTING_CUSTOMER_NOT_FOUND, EXISTING_CUSTOMER_NOT_FOUND);
    }

    if (Objects.isNull(customerResponse)) {
      throw new RegistrationException(MSG_EXISTING_CUSTOMER_NOT_FOUND, EXISTING_CUSTOMER_NOT_FOUND);
    }

    Integer customerId = Integer.parseInt(toStringValue(customerResponse.getCustomerId()));
    String customerCode = requireCbaCustomerCode(customerResponse.getCustomerCode());

    String phoneNumber =
        RegistrationHelper.normalizePhoneNumber(
            toStringValue(customerResponse.getPhoneNumberOfSignatory()));

    if (phoneNumber == null || phoneNumber.isBlank()) {
      throw new RegistrationException(MSG_EXISTING_CUSTOMER_NO_PHONE, EXISTING_CUSTOMER_NO_PHONE);
    }

    Optional<User> existingUserOpt = userRepository.findByCbaCustomerId(customerId);
    if (existingUserOpt.isPresent()) {
      User existingUser = existingUserOpt.get();

      requirePersistedCbaIdentity(existingUser);
      // Resuming here skips OTP, and a provisioned user has never proved who they are
      rejectPendingBackofficeCustomer(existingUser);

      if (!customerId.equals(existingUser.getCbaCustomerId())
          || !customerCode.equals(existingUser.getCbaCustomerCode())
          || !phoneNumber.equals(existingUser.getPhoneNumber())) {
        throw new RegistrationException(
            MSG_CBA_IDENTITY_RECONCILIATION_REQUIRED, CBA_IDENTITY_RESTART_REQUIRED);
      }

      if (Boolean.TRUE.equals(existingUser.getOnboardingComplete())) {
        throw new RegistrationException(MSG_ACCOUNT_ALREADY_ONBOARDED, ACCOUNT_ALREADY_ONBOARDED);
      }

      RegistrationStep resumeStep = determineExistingCustomerResumeStep(existingUser);
      RegistrationSession resumeSession =
          sessionService.createExistingCustomerResumeSession(
              existingUser.getPhoneNumber(), existingUser.getId(), resumeStep);

      return ExistingCustomerResponse.builder()
          .sessionReference(resumeSession.getSessionReference())
          .firstName(existingUser.getFirstName())
          .lastName(existingUser.getLastName())
          .maskedPhoneNumber(RegistrationHelper.maskPhoneNumber(existingUser.getPhoneNumber()))
          .message(MSG_EXISTING_CUSTOMER_RESUME)
          .nextStep(resumeStep.name())
          .build();
    }

    String bvn = toStringValue(customerResponse.getBvn());
    String nin = toStringValue(customerResponse.getNin());

    ExistingCustomerCacheData cacheData =
        ExistingCustomerCacheData.builder()
            .accountNumber(request.getAccountNumber())
            .cbaCustomerId(customerId)
            .cbaCustomerCode(customerCode)
            .firstName(toStringValue(customerResponse.getFirstName()))
            .lastName(toStringValue(customerResponse.getLastName()))
            .phoneNumber(phoneNumber)
            .accountStatus(toStringValue(customerResponse.getStatus()))
            .bvn(bvn != null && !bvn.isBlank() ? bvn : null)
            .nin(nin != null && !nin.isBlank() ? nin : null)
            .build();

    RegistrationSession session = sessionService.createExistingCustomerSession(phoneNumber);

    String dataCacheKey = EXISTING_CUSTOMER_DATA_CACHE_PREFIX + session.getSessionReference();
    cacheUtil.cacheObject(dataCacheKey, cacheData, SESSION_TIMEOUT_MINUTES * 60L);

    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    String otpCacheKey = RegistrationHelper.generateOtpCacheKey(session.getSessionReference());
    cacheUtil.cacheString(otpCacheKey, otp, OTP_TTL_SECONDS);

    smsService.sendOtp(phoneNumber, otp);
    log.info("Existing customer OTP sent for session {}: {}", session.getSessionReference(), otp);

    return ExistingCustomerResponse.builder()
        .sessionReference(session.getSessionReference())
        .firstName(cacheData.getFirstName())
        .lastName(cacheData.getLastName())
        .maskedPhoneNumber(RegistrationHelper.maskPhoneNumber(phoneNumber))
        .accountStatus(cacheData.getAccountStatus())
        .message(MSG_EXISTING_CUSTOMER_VERIFIED)
        .nextStep("EXISTING_CUSTOMER_OTP_VERIFICATION")
        .build();
  }

  private RegistrationStep determineExistingCustomerResumeStep(User user) {
    if (user.getPassword() == null) {
      return RegistrationStep.EXISTING_CUSTOMER_PASSWORD_SETUP;
    }
    return RegistrationStep.EXISTING_CUSTOMER_TRANSACTION_PIN_SETUP;
  }

  public ResendExistingCustomerOtpResponse resendExistingCustomerOtp(
      ResendExistingCustomerOtpRequest request) {

    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (session.getCurrentStep() != RegistrationStep.EXISTING_CUSTOMER_OTP_VERIFICATION) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    String resendCountKey =
        OTP_RESEND_COUNT_PREFIX + "existing-customer:" + request.getSessionReference();
    Long sendCount = cacheUtil.incrementAndExpire(resendCountKey, OTP_RESEND_COUNTER_TTL_SECONDS);
    if (sendCount != null && sendCount > MAX_OTP_RESENDS_PER_SESSION) {
      throw new RateLimitException(MSG_OTP_RESEND_LIMIT_REACHED, OTP_RESEND_LIMIT_REACHED);
    }

    String cooldownKey = EXISTING_CUSTOMER_RESEND_COOLDOWN_PREFIX + request.getSessionReference();
    if (cacheUtil.hasKey(cooldownKey)) {
      throw new RegistrationException(
          MSG_EXISTING_CUSTOMER_RESEND_COOLDOWN, EXISTING_CUSTOMER_RESEND_COOLDOWN);
    }

    String otp = RandomCodeGeneratorUtil.generateCode(OTP_LENGTH, OtpFormat.NUMERIC);
    String otpCacheKey = RegistrationHelper.generateOtpCacheKey(request.getSessionReference());
    cacheUtil.cacheString(otpCacheKey, otp, OTP_TTL_SECONDS);
    cacheUtil.cacheString(cooldownKey, "1", EXISTING_CUSTOMER_RESEND_COOLDOWN_SECONDS);

    smsService.sendOtp(session.getPhoneNumber(), otp);
    log.info("Existing customer OTP resent for session {}: {}", request.getSessionReference(), otp);

    return ResendExistingCustomerOtpResponse.builder()
        .sessionReference(request.getSessionReference())
        .maskedPhoneNumber(RegistrationHelper.maskPhoneNumber(session.getPhoneNumber()))
        .message(MSG_EXISTING_CUSTOMER_OTP_RESENT)
        .build();
  }

  @Transactional
  public ExistingCustomerOtpVerificationResponse verifyExistingCustomerOtp(
      ExistingCustomerOtpVerificationRequest request, HttpServletRequest httpRequest) {

    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (!session.canProceedToStep(RegistrationStep.EXISTING_CUSTOMER_OTP_VERIFICATION)) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    String dataCacheKey = EXISTING_CUSTOMER_DATA_CACHE_PREFIX + request.getSessionReference();
    ExistingCustomerCacheData cacheData =
        cacheUtil.getCachedObject(dataCacheKey, ExistingCustomerCacheData.class);
    if (cacheData == null) {
      throw new RegistrationException(
          MSG_CBA_IDENTITY_RESTART_REQUIRED, CBA_IDENTITY_RESTART_REQUIRED);
    }

    requireCbaCustomerCode(cacheData.getCbaCustomerCode());
    if (!StringUtils.hasText(cacheData.getPhoneNumber())
        || !cacheData.getPhoneNumber().equals(session.getPhoneNumber())) {
      throw new RegistrationException(
          MSG_CBA_IDENTITY_RESTART_REQUIRED, CBA_IDENTITY_RESTART_REQUIRED);
    }

    String otpCacheKey = RegistrationHelper.generateOtpCacheKey(request.getSessionReference());
    String cachedOtp = cacheUtil.getCachedString(otpCacheKey);

    if (cachedOtp == null || !cachedOtp.equals(request.getOtp())) {
      throw new RegistrationException(MSG_INVALID_OTP, INVALID_OTP);
    }

    User user = mapper.toExistingCustomerUser(cacheData);
    user = userRepository.save(user);

    DeviceInfo deviceInfo = DeviceInfoExtractor.extractDeviceInfo(httpRequest);
    outboxService.publish(
        EXISTING_CUSTOMER_ACCOUNT_REQUESTED,
        mapper.toExistingCustomerAccountRequestedEvent(
            user, cacheData.getAccountNumber(), deviceInfo));

    cacheUtil.deleteKey(otpCacheKey);
    cacheUtil.deleteKey(dataCacheKey);
    sessionService.markExistingCustomerOtpVerified(request.getSessionReference(), user.getId());

    log.info("Existing customer persisted at OTP verification. userId: {}", user.getId());

    return ExistingCustomerOtpVerificationResponse.builder()
        .sessionReference(request.getSessionReference())
        .message(MSG_EXISTING_CUSTOMER_OTP_VERIFIED)
        .nextStep("EXISTING_CUSTOMER_PASSWORD_SETUP")
        .build();
  }

  @Transactional
  public ExistingCustomerPasswordSetupResponse existingCustomerPasswordSetup(
      ExistingCustomerPasswordSetupRequest request) {

    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (!session.canProceedToStep(RegistrationStep.EXISTING_CUSTOMER_PASSWORD_SETUP)) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    User user =
        userRepository
            .findById(session.getUserId())
            .orElseThrow(() -> new RegistrationException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    requirePersistedCbaIdentity(user);

    user.setPassword(passwordEncoder.encode(request.getPassword()));
    userRepository.save(user);

    sessionService.markExistingCustomerPasswordSet(request.getSessionReference());

    return ExistingCustomerPasswordSetupResponse.builder()
        .sessionReference(request.getSessionReference())
        .message(MSG_EXISTING_CUSTOMER_PASSWORD_SET)
        .nextStep("EXISTING_CUSTOMER_TRANSACTION_PIN_SETUP")
        .build();
  }

  @Transactional
  public ExistingCustomerAccountCreationResponse existingCustomerTransactionPinSetup(
      ExistingCustomerTransactionPinSetupRequest request, HttpServletRequest httpRequest) {

    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    if (!session.canProceedToStep(RegistrationStep.EXISTING_CUSTOMER_TRANSACTION_PIN_SETUP)) {
      throw new RegistrationException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    User user =
        userRepository
            .findById(session.getUserId())
            .orElseThrow(() -> new RegistrationException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    requirePersistedCbaIdentity(user);

    user.setTransactionPin(passwordEncoder.encode(request.getTransactionPin()));
    user.setOnboardingComplete(true);
    userRepository.save(user);

    DeviceInfo deviceInfo = DeviceInfoExtractor.extractDeviceInfo(httpRequest);
    deviceService.registerDevice(user, deviceInfo, true);

    String accessToken = generateAccessToken(user);

    sessionService.completeSession(request.getSessionReference());

    log.info("Existing customer onboarding complete for userId: {}", user.getId());

    return mapper.toExistingCustomerAccountCreationResponse(
        user, accessToken, MSG_EXISTING_CUSTOMER_ACCOUNT_CREATED);
  }

  private String generateAccessToken(User user) {
    return jwtService.generateAccessToken(
        user.getId(), user.getRole().name(), JwtClaims.forUser(user));
  }

  @Transactional
  public void recordIdentityConsent(IdentityConsentRequest request) {
    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    String consentFor;
    if (Boolean.TRUE.equals(request.getBvnConsent())) {
      consentFor = IDENTITY_TYPE_BVN;
    } else if (Boolean.TRUE.equals(request.getNinConsent())) {
      consentFor = IDENTITY_TYPE_NIN;
    } else {
      throw new RegistrationException(MSG_INVALID_CONSENT_TYPE, INVALID_CONSENT_TYPE);
    }

    User user =
        userRepository
            .findById(session.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    if (IDENTITY_TYPE_BVN.equals(consentFor)) {
      user.setBvnConsentGranted(true);
    } else {
      user.setNinConsentGranted(true);
    }
    userRepository.save(user);

    log.info("Identity consent recorded for userId={} consentFor={}", user.getId(), consentFor);
  }

  @Transactional
  public void recordAccountOpeningConsent(AccountOpeningConsentRequest request) {
    RegistrationSession session =
        sessionService.getSessionByReference(request.getSessionReference());

    User user =
        userRepository
            .findById(session.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    user.setAccountOpeningConsentGranted(true);
    userRepository.save(user);

    String fullName =
        ((user.getFirstName() != null ? user.getFirstName() : "")
                + " "
                + (user.getLastName() != null ? user.getLastName() : ""))
            .trim();

    String identityConsentFor =
        Boolean.TRUE.equals(user.getBvnConsentGranted()) ? IDENTITY_TYPE_BVN : IDENTITY_TYPE_NIN;
    String identityTypeFull =
        IDENTITY_TYPE_BVN.equals(identityConsentFor)
            ? IDENTITY_TYPE_BVN_FULL
            : IDENTITY_TYPE_NIN_FULL;
    String identityConsentText =
        String.format(IDENTITY_CONSENT_TEXT_TEMPLATE, fullName, identityTypeFull);

    outboxService.publish(
        IDENTITY_CONSENT_RECORDED,
        IdentityConsentRecordedEvent.builder()
            .userId(user.getId())
            .fullName(fullName)
            .consentFor(identityConsentFor)
            .consentText(identityConsentText)
            .build());

    String accountOpeningConsentText =
        String.format(ACCOUNT_OPENING_CONSENT_TEXT_TEMPLATE, fullName);

    outboxService.publish(
        ACCOUNT_OPENING_CONSENT_RECORDED,
        AccountOpeningConsentRecordedEvent.builder()
            .userId(user.getId())
            .fullName(fullName)
            .consentText(accountOpeningConsentText)
            .build());

    log.info(
        "Consent events published for userId={} identityConsentFor={}",
        user.getId(),
        identityConsentFor);
  }

  private String toStringValue(Object value) {
    return value == null ? null : String.valueOf(value);
  }

  private String requireCbaCustomerCode(Object value) {

    if (value instanceof String code && StringUtils.hasText(code) && code.equals(code.strip())) {
      return code;
    }

    throw new RegistrationException(
        MSG_CBA_IDENTITY_RESTART_REQUIRED, CBA_IDENTITY_RESTART_REQUIRED);
  }

  private void requirePersistedCbaIdentity(User user) {

    if (user.getCbaCustomerId() == null || !StringUtils.hasText(user.getCbaCustomerCode())) {
      throw new RegistrationException(
          MSG_CBA_IDENTITY_RECONCILIATION_REQUIRED, CBA_IDENTITY_RESTART_REQUIRED);
    }
  }
}

package com.fundquest.digitalbanking.onboarding.controller;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.common.ratelimiter.RateLimiter;
import com.fundquest.digitalbanking.onboarding.dto.request.*;
import com.fundquest.digitalbanking.onboarding.dto.response.*;
import com.fundquest.digitalbanking.onboarding.facade.RegistrationFacade;
import com.fundquest.digitalbanking.util.ClientHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(ONBOARDING_BASE_PATH)
@Tag(name = TAG_REGISTRATION, description = TAG_REGISTRATION_DESCRIPTION)
public class RegistrationController {

  private final RegistrationFacade registrationFacade;

  @PostMapping(PHONE_NUMBER_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_INITIATE_REGISTRATION)
  @Operation(summary = OP_PHONE_NUMBER_SUMMARY, description = OP_PHONE_NUMBER_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<PhoneNumberResponse>> initiateRegistration(
      @Valid @RequestBody PhoneNumberRequest request) {

    PhoneNumberResponse response = registrationFacade.initiateRegistration(request);
    ApiResponseJson<PhoneNumberResponse> apiResponse =
        ClientHelper.buildResponse(response.getMessage(), "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(VERIFY_OTP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_VERIFY_OTP)
  @Operation(summary = OP_VERIFY_OTP_SUMMARY, description = OP_VERIFY_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<OtpVerificationResponse>> verifyOtp(
      @Valid @RequestBody OtpVerificationRequest request) {

    OtpVerificationResponse response = registrationFacade.verifyOtp(request);
    ApiResponseJson<OtpVerificationResponse> apiResponse =
        ClientHelper.buildResponse(MSG_OTP_VERIFIED, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(RESEND_OTP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_RESEND_OTP)
  @Operation(summary = OP_RESEND_OTP_SUMMARY, description = OP_RESEND_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ResendOtpResponse>> resendOtp(
      @Valid @RequestBody ResendOtpRequest request) {

    ResendOtpResponse response = registrationFacade.resendOtp(request);
    ApiResponseJson<ResendOtpResponse> apiResponse =
        ClientHelper.buildResponse(MSG_OTP_RESENT, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(ACCOUNT_PURPOSE_ENDPOINT)
  @Operation(summary = OP_ACCOUNT_PURPOSE_SUMMARY, description = OP_ACCOUNT_PURPOSE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<AccountPurposeResponse>> submitAccountPurpose(
      @Valid @RequestBody AccountPurposeRequest request) {

    AccountPurposeResponse response = registrationFacade.submitAccountPurpose(request);
    ApiResponseJson<AccountPurposeResponse> apiResponse =
        ClientHelper.buildResponse(MSG_ACCOUNT_PURPOSE_SAVED, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(PASSWORD_SETUP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_PASSWORD_SETUP)
  @Operation(summary = OP_PASSWORD_SETUP_SUMMARY, description = OP_PASSWORD_SETUP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<PasswordSetupResponse>> setupPassword(
      @Valid @RequestBody PasswordSetupRequest request) {

    PasswordSetupResponse response = registrationFacade.setupPassword(request);
    ApiResponseJson<PasswordSetupResponse> apiResponse =
        ClientHelper.buildResponse(MSG_PASSWORD_SET, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(DASHBOARD_ACCESS_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_DASHBOARD_ACCESS)
  @Operation(summary = OP_DASHBOARD_ACCESS_SUMMARY, description = OP_DASHBOARD_ACCESS_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<DashboardAccessResponse>> handleDashboardAccess(
      @Valid @RequestBody DashboardAccessRequest request, HttpServletRequest httpRequest) {

    DashboardAccessResponse response =
        registrationFacade.handleDashboardAccess(request, httpRequest);

    String message =
        request.getContinueOnboarding() ? MSG_CONTINUE_ONBOARDING : MSG_DASHBOARD_ACCESS_GRANTED;

    ApiResponseJson<DashboardAccessResponse> apiResponse =
        ClientHelper.buildResponse(message, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(EMAIL_CAPTURE_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_EMAIL_CAPTURE)
  @Operation(summary = OP_EMAIL_CAPTURE_SUMMARY, description = OP_EMAIL_CAPTURE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<EmailCaptureResponse>> captureEmail(
      @Valid @RequestBody EmailCaptureRequest request) {

    EmailCaptureResponse response = registrationFacade.captureEmail(request);
    ApiResponseJson<EmailCaptureResponse> apiResponse =
        ClientHelper.buildResponse(MSG_EMAIL_OTP_SENT, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(VERIFY_EMAIL_OTP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_VERIFY_EMAIL_OTP)
  @Operation(summary = OP_VERIFY_EMAIL_OTP_SUMMARY, description = OP_VERIFY_EMAIL_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<EmailOtpVerificationResponse>> verifyEmailOtp(
      @Valid @RequestBody EmailOtpVerificationRequest request) {

    EmailOtpVerificationResponse response = registrationFacade.verifyEmailOtp(request);
    ApiResponseJson<EmailOtpVerificationResponse> apiResponse =
        ClientHelper.buildResponse(MSG_EMAIL_OTP_VERIFIED, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(RESEND_EMAIL_OTP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_RESEND_EMAIL_OTP)
  @Operation(summary = OP_RESEND_EMAIL_OTP_SUMMARY, description = OP_RESEND_EMAIL_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<EmailCaptureResponse>> resendEmailOtp(
      @Valid @RequestBody ResendEmailOtpRequest request) {

    EmailCaptureResponse response = registrationFacade.resendEmailOtp(request);
    ApiResponseJson<EmailCaptureResponse> apiResponse =
        ClientHelper.buildResponse(MSG_EMAIL_OTP_RESENT, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(IDENTITY_VERIFICATION_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_IDENTITY_VERIFICATION)
  @Operation(
      summary = OP_IDENTITY_VERIFICATION_SUMMARY,
      description = OP_IDENTITY_VERIFICATION_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<OnboardingIdentityVerificationResponse>> verifyIdentity(
      @Valid @RequestBody IdentityVerificationRequest request) {

    OnboardingIdentityVerificationResponse response = registrationFacade.verifyIdentity(request);
    ApiResponseJson<OnboardingIdentityVerificationResponse> apiResponse =
        ClientHelper.buildResponse(MSG_IDENTITY_VERIFIED, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(ACCOUNT_OPENING_CONSENT_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_ACCOUNT_OPENING_CONSENT)
  @Operation(
      summary = OP_ACCOUNT_OPENING_CONSENT_SUMMARY,
      description = OP_ACCOUNT_OPENING_CONSENT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> recordAccountOpeningConsent(
      @Valid @RequestBody AccountOpeningConsentRequest request) {
    registrationFacade.recordAccountOpeningConsent(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_ACCOUNT_OPENING_CONSENT_RECORDED, "", null, true));
  }

  @PostMapping(IDENTITY_CONSENT_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_IDENTITY_CONSENT)
  @Operation(summary = OP_IDENTITY_CONSENT_SUMMARY, description = OP_IDENTITY_CONSENT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> recordIdentityConsent(
      @Valid @RequestBody IdentityConsentRequest request) {
    registrationFacade.recordIdentityConsent(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_IDENTITY_CONSENT_RECORDED, "", null, true));
  }

  @PostMapping(CONFIRM_IDENTITY_ENDPOINT)
  @Operation(summary = OP_CONFIRM_IDENTITY_SUMMARY, description = OP_CONFIRM_IDENTITY_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<IdentityConfirmationResponse>> confirmIdentity(
      @Valid @RequestBody IdentityConfirmationRequest request) {

    IdentityConfirmationResponse response = registrationFacade.confirmIdentity(request);
    ApiResponseJson<IdentityConfirmationResponse> apiResponse =
        ClientHelper.buildResponse(response.getMessage(), "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(SELFIE_VERIFICATION_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_SELFIE_VERIFICATION)
  @Operation(
      summary = OP_SELFIE_VERIFICATION_SUMMARY,
      description = OP_SELFIE_VERIFICATION_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<SelfieVerificationResponse>> verifySelfie(
      @Valid @RequestBody SelfieVerificationRequest request) {

    SelfieVerificationResponse response = registrationFacade.verifySelfie(request);
    ApiResponseJson<SelfieVerificationResponse> apiResponse =
        ClientHelper.buildResponse(MSG_SELFIE_VERIFIED, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(TRANSACTION_PIN_SETUP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_TRANSACTION_PIN_SETUP)
  @Operation(
      summary = OP_TRANSACTION_PIN_SETUP_SUMMARY,
      description = OP_TRANSACTION_PIN_SETUP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<AccountCreationResponse>> setupTransactionPin(
      @Valid @RequestBody TransactionPinSetupRequest request, HttpServletRequest httpRequest) {

    AccountCreationResponse response = registrationFacade.setupTransactionPin(request, httpRequest);
    ApiResponseJson<AccountCreationResponse> apiResponse =
        ClientHelper.buildResponse(MSG_ACCOUNT_CREATED, MSG_WELCOME_FUNDQUEST, response, true);
    return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
  }

  @PostMapping(RESUME_ONBOARDING_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_RESUME_ONBOARDING)
  @Operation(summary = OP_RESUME_ONBOARDING_SUMMARY, description = OP_RESUME_ONBOARDING_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ResumeOnboardingResponse>> resumeOnboarding(
      HttpServletRequest httpRequest) {

    ResumeOnboardingResponse response = registrationFacade.resumeOnboarding(httpRequest);
    ApiResponseJson<ResumeOnboardingResponse> apiResponse =
        ClientHelper.buildResponse(MSG_ONBOARDING_RESUMED, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(EXISTING_CUSTOMER_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_EXISTING_CUSTOMER)
  @Operation(summary = OP_EXISTING_CUSTOMER_SUMMARY, description = OP_EXISTING_CUSTOMER_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ExistingCustomerResponse>> verifyExistingCustomer(
      @Valid @RequestBody ExistingCustomerRequest request) {

    ExistingCustomerResponse response = registrationFacade.verifyExistingCustomer(request);
    ApiResponseJson<ExistingCustomerResponse> apiResponse =
        ClientHelper.buildResponse(response.getMessage(), "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(EXISTING_CUSTOMER_RESEND_OTP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_EXISTING_CUSTOMER_RESEND_OTP)
  @Operation(
      summary = OP_EXISTING_CUSTOMER_RESEND_OTP_SUMMARY,
      description = OP_EXISTING_CUSTOMER_RESEND_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ResendExistingCustomerOtpResponse>>
      resendExistingCustomerOtp(@Valid @RequestBody ResendExistingCustomerOtpRequest request) {

    ResendExistingCustomerOtpResponse response =
        registrationFacade.resendExistingCustomerOtp(request);
    ApiResponseJson<ResendExistingCustomerOtpResponse> apiResponse =
        ClientHelper.buildResponse(MSG_EXISTING_CUSTOMER_OTP_RESENT, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(EXISTING_CUSTOMER_VERIFY_OTP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_EXISTING_CUSTOMER_VERIFY_OTP)
  @Operation(
      summary = OP_EXISTING_CUSTOMER_VERIFY_OTP_SUMMARY,
      description = OP_EXISTING_CUSTOMER_VERIFY_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ExistingCustomerOtpVerificationResponse>>
      verifyExistingCustomerOtp(
          @Valid @RequestBody ExistingCustomerOtpVerificationRequest request,
          HttpServletRequest httpRequest) {

    ExistingCustomerOtpVerificationResponse response =
        registrationFacade.verifyExistingCustomerOtp(request, httpRequest);
    ApiResponseJson<ExistingCustomerOtpVerificationResponse> apiResponse =
        ClientHelper.buildResponse(MSG_EXISTING_CUSTOMER_OTP_VERIFIED, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(EXISTING_CUSTOMER_PASSWORD_SETUP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_EXISTING_CUSTOMER_PASSWORD_SETUP)
  @Operation(
      summary = OP_EXISTING_CUSTOMER_PASSWORD_SETUP_SUMMARY,
      description = OP_EXISTING_CUSTOMER_PASSWORD_SETUP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ExistingCustomerPasswordSetupResponse>>
      existingCustomerPasswordSetup(
          @Valid @RequestBody ExistingCustomerPasswordSetupRequest request) {

    ExistingCustomerPasswordSetupResponse response =
        registrationFacade.existingCustomerPasswordSetup(request);
    ApiResponseJson<ExistingCustomerPasswordSetupResponse> apiResponse =
        ClientHelper.buildResponse(MSG_EXISTING_CUSTOMER_PASSWORD_SET, "", response, true);
    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(EXISTING_CUSTOMER_TRANSACTION_PIN_SETUP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_EXISTING_CUSTOMER_TRANSACTION_PIN)
  @Operation(
      summary = OP_EXISTING_CUSTOMER_TRANSACTION_PIN_SUMMARY,
      description = OP_EXISTING_CUSTOMER_TRANSACTION_PIN_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ExistingCustomerAccountCreationResponse>>
      existingCustomerTransactionPinSetup(
          @Valid @RequestBody ExistingCustomerTransactionPinSetupRequest request,
          HttpServletRequest httpRequest) {

    ExistingCustomerAccountCreationResponse response =
        registrationFacade.existingCustomerTransactionPinSetup(request, httpRequest);
    ApiResponseJson<ExistingCustomerAccountCreationResponse> apiResponse =
        ClientHelper.buildResponse(
            MSG_EXISTING_CUSTOMER_ACCOUNT_CREATED, MSG_WELCOME_FUNDQUEST, response, true);
    return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
  }
}

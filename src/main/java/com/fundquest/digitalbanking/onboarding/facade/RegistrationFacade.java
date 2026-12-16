package com.fundquest.digitalbanking.onboarding.facade;

import com.fundquest.digitalbanking.onboarding.dto.request.*;
import com.fundquest.digitalbanking.onboarding.dto.response.*;
import com.fundquest.digitalbanking.onboarding.service.RegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationFacade {

  private final RegistrationService registrationService;

  public PhoneNumberResponse initiateRegistration(PhoneNumberRequest request) {
    return registrationService.initiateRegistration(request);
  }

  public OtpVerificationResponse verifyOtp(OtpVerificationRequest request) {
    return registrationService.verifyOtp(request);
  }

  public AccountPurposeResponse submitAccountPurpose(AccountPurposeRequest request) {
    return registrationService.submitAccountPurpose(request);
  }

  public ResendOtpResponse resendOtp(ResendOtpRequest request) {
    return registrationService.resendOtp(request);
  }

  public PasswordSetupResponse setupPassword(PasswordSetupRequest request) {
    return registrationService.setupPassword(request);
  }

  public DashboardAccessResponse handleDashboardAccess(
      DashboardAccessRequest request, HttpServletRequest httpRequest) {
    return registrationService.handleDashboardAccess(request, httpRequest);
  }

  public EmailCaptureResponse captureEmail(EmailCaptureRequest request) {
    return registrationService.captureEmail(request);
  }

  public EmailOtpVerificationResponse verifyEmailOtp(EmailOtpVerificationRequest request) {
    return registrationService.verifyEmailOtp(request);
  }

  public EmailCaptureResponse resendEmailOtp(ResendEmailOtpRequest request) {
    return registrationService.resendEmailOtp(request);
  }

  public OnboardingIdentityVerificationResponse verifyIdentity(
      IdentityVerificationRequest request) {
    return registrationService.verifyIdentity(request);
  }

  public IdentityConfirmationResponse confirmIdentity(IdentityConfirmationRequest request) {
    return registrationService.confirmIdentity(request);
  }

  public SelfieVerificationResponse verifySelfie(SelfieVerificationRequest request) {
    return registrationService.verifySelfie(request);
  }

  public AccountCreationResponse setupTransactionPin(
      TransactionPinSetupRequest request, HttpServletRequest httpRequest) {
    return registrationService.setupTransactionPin(request, httpRequest);
  }

  public ResumeOnboardingResponse resumeOnboarding(HttpServletRequest httpRequest) {
    return registrationService.resumeOnboarding(httpRequest);
  }

  public ExistingCustomerResponse verifyExistingCustomer(ExistingCustomerRequest request) {
    return registrationService.verifyExistingCustomer(request);
  }

  public ExistingCustomerOtpVerificationResponse verifyExistingCustomerOtp(
      ExistingCustomerOtpVerificationRequest request, HttpServletRequest httpRequest) {
    return registrationService.verifyExistingCustomerOtp(request, httpRequest);
  }

  public ResendExistingCustomerOtpResponse resendExistingCustomerOtp(
      ResendExistingCustomerOtpRequest request) {
    return registrationService.resendExistingCustomerOtp(request);
  }

  public ExistingCustomerPasswordSetupResponse existingCustomerPasswordSetup(
      ExistingCustomerPasswordSetupRequest request) {
    return registrationService.existingCustomerPasswordSetup(request);
  }

  public ExistingCustomerAccountCreationResponse existingCustomerTransactionPinSetup(
      ExistingCustomerTransactionPinSetupRequest request, HttpServletRequest httpRequest) {
    return registrationService.existingCustomerTransactionPinSetup(request, httpRequest);
  }

  public void recordIdentityConsent(IdentityConsentRequest request) {
    registrationService.recordIdentityConsent(request);
  }

  public void recordAccountOpeningConsent(AccountOpeningConsentRequest request) {
    registrationService.recordAccountOpeningConsent(request);
  }
}

package com.fundquest.digitalbanking.onboarding.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.SESSION_TIMEOUT_MINUTES;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

import com.fundquest.digitalbanking.exception.SessionException;
import com.fundquest.digitalbanking.models.entity.RegistrationSession;
import com.fundquest.digitalbanking.models.enumeration.AccountPurpose;
import com.fundquest.digitalbanking.models.enumeration.IdentityType;
import com.fundquest.digitalbanking.models.enumeration.RegistrationStep;
import com.fundquest.digitalbanking.models.enumeration.SessionStatus;
import com.fundquest.digitalbanking.models.enumeration.SessionType;
import com.fundquest.digitalbanking.repository.RegistrationSessionRepository;
import com.github.f4b6a3.ulid.UlidCreator;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationSessionService {

  private final RegistrationSessionRepository sessionRepository;

  @Transactional
  public RegistrationSession createSession(String phoneNumber) {
    return sessionRepository
        .findByPhoneNumberAndStatus(phoneNumber, SessionStatus.IN_PROGRESS)
        .map(
            existingSession -> {
              if (existingSession.isExpired()) {
                existingSession.setStatus(SessionStatus.EXPIRED);
                sessionRepository.save(existingSession);
                return createNewSession(phoneNumber);
              } else {
                resetSession(existingSession);
                return sessionRepository.save(existingSession);
              }
            })
        .orElseGet(() -> createNewSession(phoneNumber));
  }

  @Transactional(readOnly = true)
  public RegistrationSession getSessionByReference(String sessionReference) {
    RegistrationSession session =
        sessionRepository
            .findBySessionReference(sessionReference)
            .orElseThrow(() -> new SessionException(MSG_SESSION_NOT_FOUND, SESSION_NOT_FOUND));

    if (session.getStatus() == SessionStatus.COMPLETED) {
      throw new SessionException(MSG_SESSION_ALREADY_COMPLETED, SESSION_ALREADY_COMPLETED);
    }

    if (session.isExpired()) {
      throw new SessionException(MSG_SESSION_EXPIRED, SESSION_EXPIRED);
    }

    return session;
  }

  @Transactional
  public void validateAndProgressStep(String sessionReference, RegistrationStep requestedStep) {
    RegistrationSession session = getSessionByReference(sessionReference);

    if (!session.canProceedToStep(requestedStep)) {
      log.error(
          "Invalid step progression. Current: {}, Requested: {}, Session: {}",
          session.getCurrentStep(),
          requestedStep,
          sessionReference);
      throw new SessionException(MSG_INVALID_STEP_PROGRESSION, INVALID_STEP_PROGRESSION);
    }

    session.setCurrentStep(requestedStep);
    sessionRepository.save(session);
  }

  @Transactional
  public void markOtpVerified(String sessionReference) {
    RegistrationSession session = getSessionByReference(sessionReference);
    session.setOtpVerified(true);
    session.setCurrentStep(RegistrationStep.OTP_VERIFICATION);
    sessionRepository.save(session);
  }

  @Transactional
  public void markAccountPurposeSet(
      String sessionReference, AccountPurpose purpose, String otherDescription) {
    RegistrationSession session = getSessionByReference(sessionReference);
    session.setAccountPurpose(purpose);
    session.setAccountPurposeOther(purpose == AccountPurpose.OTHER ? otherDescription : null);
    session.setCurrentStep(RegistrationStep.ACCOUNT_PURPOSE);
    sessionRepository.save(session);
  }

  @Transactional
  public void markPasswordSet(String sessionReference, String userId) {
    RegistrationSession session = getSessionByReference(sessionReference);
    session.setPasswordSet(true);
    session.setUserId(userId);
    session.setCurrentStep(RegistrationStep.PASSWORD_SETUP);
    sessionRepository.save(session);
  }

  @Transactional
  public void markDashboardAccessGranted(String sessionReference) {
    RegistrationSession session = getSessionByReference(sessionReference);
    session.setDashboardAccessGranted(true);
    sessionRepository.save(session);
  }

  @Transactional
  public void markEmailCaptured(String sessionReference) {
    RegistrationSession session = getSessionByReference(sessionReference);
    session.setEmailCaptured(true);
    session.setCurrentStep(RegistrationStep.EMAIL_CAPTURE);
    sessionRepository.save(session);
  }

  @Transactional
  public void markEmailOtpVerified(String sessionReference) {
    RegistrationSession session = getSessionByReference(sessionReference);
    session.setEmailOtpVerified(true);
    session.setCurrentStep(RegistrationStep.EMAIL_OTP_VERIFICATION);
    sessionRepository.save(session);
  }

  @Transactional
  public void markIdentityVerified(
      String sessionReference, String identityNumber, IdentityType identityType) {
    RegistrationSession session = getSessionByReference(sessionReference);

    session.setIdentityType(identityType);

    if (identityType == IdentityType.BVN) {
      session.setBvn(identityNumber);
    } else if (identityType == IdentityType.NIN) {
      session.setNin(identityNumber);
    }

    session.setIdentityVerified(true);
    session.setCurrentStep(RegistrationStep.IDENTITY_VERIFICATION);
    sessionRepository.save(session);
  }

  @Transactional
  public void markIdentityConfirmed(String sessionReference) {
    RegistrationSession session = getSessionByReference(sessionReference);
    session.setIdentityConfirmed(true);
    session.setCurrentStep(RegistrationStep.IDENTITY_CONFIRMATION);
    sessionRepository.save(session);
  }

  @Transactional
  public void markSelfieVerified(String sessionReference) {
    RegistrationSession session = getSessionByReference(sessionReference);
    session.setSelfieVerified(true);
    session.setCurrentStep(RegistrationStep.SELFIE_VERIFICATION);
    sessionRepository.save(session);
  }

  @Transactional
  public void markTransactionPinSet(String sessionReference) {
    RegistrationSession session = getSessionByReference(sessionReference);
    session.setTransactionPinSet(true);
    session.setCurrentStep(RegistrationStep.TRANSACTION_PIN_SETUP);
    sessionRepository.save(session);
  }

  @Transactional
  public void completeSession(String sessionReference) {
    RegistrationSession session = getSessionByReference(sessionReference);
    session.setCurrentStep(RegistrationStep.COMPLETED);
    session.setStatus(SessionStatus.COMPLETED);
    sessionRepository.save(session);
  }

  @Transactional
  public RegistrationSession createResumeSession(
      String phoneNumber, String userId, RegistrationStep resumeStep) {

    sessionRepository
        .findByPhoneNumberAndStatus(phoneNumber, SessionStatus.IN_PROGRESS)
        .ifPresent(
            existingSession -> {
              existingSession.setStatus(SessionStatus.EXPIRED);
              sessionRepository.save(existingSession);
            });

    RegistrationSession session = new RegistrationSession();
    session.setSessionReference(UlidCreator.getMonotonicUlid().toString());
    session.setPhoneNumber(phoneNumber);
    session.setUserId(userId);
    session.setCurrentStep(resumeStep);
    session.setStatus(SessionStatus.IN_PROGRESS);
    session.setExpiresAt(OffsetDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES));

    // Everything before resume point is already done
    session.setOtpVerified(true);
    session.setPasswordSet(true);
    session.setDashboardAccessGranted(true);
    session.setEmailCaptured(resumeStep.ordinal() > RegistrationStep.EMAIL_CAPTURE.ordinal());
    session.setEmailOtpVerified(
        resumeStep.ordinal() > RegistrationStep.EMAIL_OTP_VERIFICATION.ordinal());
    session.setIdentityVerified(
        resumeStep.ordinal() > RegistrationStep.IDENTITY_VERIFICATION.ordinal());
    session.setIdentityConfirmed(
        resumeStep.ordinal() > RegistrationStep.IDENTITY_CONFIRMATION.ordinal());
    session.setSelfieVerified(
        resumeStep.ordinal() > RegistrationStep.SELFIE_VERIFICATION.ordinal());
    session.setTransactionPinSet(
        resumeStep.ordinal() > RegistrationStep.TRANSACTION_PIN_SETUP.ordinal());

    return sessionRepository.save(session);
  }

  @Transactional
  public RegistrationSession createExistingCustomerResumeSession(
      String phoneNumber, String userId, RegistrationStep resumeStep) {

    sessionRepository
        .findByPhoneNumberAndStatus(phoneNumber, SessionStatus.IN_PROGRESS)
        .ifPresent(
            existing -> {
              existing.setStatus(SessionStatus.EXPIRED);
              sessionRepository.save(existing);
            });

    RegistrationSession session = new RegistrationSession();
    session.setSessionReference(UlidCreator.getMonotonicUlid().toString());
    session.setPhoneNumber(phoneNumber);
    session.setUserId(userId);
    session.setSessionType(SessionType.EXISTING_CUSTOMER);
    session.setStatus(SessionStatus.IN_PROGRESS);
    session.setExpiresAt(OffsetDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES));

    if (resumeStep == RegistrationStep.EXISTING_CUSTOMER_PASSWORD_SETUP) {
      session.setCurrentStep(RegistrationStep.EXISTING_CUSTOMER_OTP_VERIFICATION);
      session.setOtpVerified(true);
    } else if (resumeStep == RegistrationStep.EXISTING_CUSTOMER_TRANSACTION_PIN_SETUP) {
      session.setCurrentStep(RegistrationStep.EXISTING_CUSTOMER_PASSWORD_SETUP);
      session.setOtpVerified(true);
      session.setPasswordSet(true);
    }

    return sessionRepository.save(session);
  }

  @Transactional
  public RegistrationSession createExistingCustomerSession(String phoneNumber) {
    // Expire any active session for this phone number
    sessionRepository
        .findByPhoneNumberAndStatus(phoneNumber, SessionStatus.IN_PROGRESS)
        .ifPresent(
            existing -> {
              existing.setStatus(SessionStatus.EXPIRED);
              sessionRepository.save(existing);
            });

    RegistrationSession session = new RegistrationSession();
    session.setSessionReference(UlidCreator.getMonotonicUlid().toString());
    session.setPhoneNumber(phoneNumber);
    session.setSessionType(SessionType.EXISTING_CUSTOMER);
    session.setCurrentStep(RegistrationStep.PHONE_NUMBER_ENTRY);
    session.setStatus(SessionStatus.IN_PROGRESS);
    session.setExpiresAt(OffsetDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES));
    return sessionRepository.save(session);
  }

  @Transactional
  public void markExistingCustomerOtpVerified(String sessionReference, String userId) {
    RegistrationSession session = getSessionByReference(sessionReference);
    session.setOtpVerified(true);
    session.setUserId(userId);
    session.setCurrentStep(RegistrationStep.EXISTING_CUSTOMER_OTP_VERIFICATION);
    sessionRepository.save(session);
  }

  @Transactional
  public void markExistingCustomerPasswordSet(String sessionReference) {
    RegistrationSession session = getSessionByReference(sessionReference);
    session.setPasswordSet(true);
    session.setCurrentStep(RegistrationStep.EXISTING_CUSTOMER_PASSWORD_SETUP);
    sessionRepository.save(session);
  }

  private RegistrationSession createNewSession(String phoneNumber) {
    RegistrationSession session = new RegistrationSession();
    session.setSessionReference(UlidCreator.getMonotonicUlid().toString());
    session.setPhoneNumber(phoneNumber);
    session.setCurrentStep(RegistrationStep.PHONE_NUMBER_ENTRY);
    session.setStatus(SessionStatus.IN_PROGRESS);
    session.setOtpVerified(false);
    session.setPasswordSet(false);
    session.setIdentityVerified(false);
    session.setIdentityConfirmed(false);
    session.setSelfieVerified(false);
    session.setTransactionPinSet(false);
    session.setDashboardAccessGranted(false);
    session.setExpiresAt(OffsetDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES));
    return sessionRepository.save(session);
  }

  private void resetSession(RegistrationSession session) {
    session.setCurrentStep(RegistrationStep.PHONE_NUMBER_ENTRY);
    session.setOtpVerified(false);
    session.setPasswordSet(false);
    session.setEmailCaptured(false);
    session.setEmailOtpVerified(false);
    session.setIdentityVerified(false);
    session.setIdentityConfirmed(false);
    session.setSelfieVerified(false);
    session.setTransactionPinSet(false);
    session.setDashboardAccessGranted(false);
    session.setBvn(null);
    session.setNin(null);
    session.setIdentityType(null);
    session.setUserId(null);
    session.setExpiresAt(OffsetDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES));
  }

  @Transactional
  public int cleanupExpiredSessions() {
    OffsetDateTime cutoffTime = OffsetDateTime.now().minusMinutes(SESSION_TIMEOUT_MINUTES * 2);
    int count = sessionRepository.markExpiredSessions(cutoffTime);

    if (count > 0) {
      log.info("Marked {} expired sessions", count);
    }

    return count;
  }

  @Transactional
  public void resetToIdentityVerification(String sessionReference) {
    RegistrationSession session = getSessionByReference(sessionReference);

    session.setCurrentStep(RegistrationStep.EMAIL_OTP_VERIFICATION);
    session.setIdentityVerified(false);
    session.setIdentityConfirmed(false);
    session.setBvn(null);
    session.setNin(null);
    session.setIdentityType(null);

    sessionRepository.save(session);
  }
}

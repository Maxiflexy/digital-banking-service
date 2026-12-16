package com.fundquest.digitalbanking.models.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.models.enumeration.AccountPurpose;
import com.fundquest.digitalbanking.models.enumeration.AccountType;
import com.fundquest.digitalbanking.models.enumeration.IdentityType;
import com.fundquest.digitalbanking.models.enumeration.RegistrationStep;
import com.fundquest.digitalbanking.models.enumeration.SessionStatus;
import com.fundquest.digitalbanking.models.enumeration.SessionType;
import com.fundquest.digitalbanking.models.enumeration.converter.AccountPurposeConverter;
import com.fundquest.digitalbanking.models.enumeration.converter.IdentityTypeConverter;
import com.fundquest.digitalbanking.models.enumeration.converter.RegistrationStepConverter;
import com.fundquest.digitalbanking.models.enumeration.converter.SessionStatusConverter;
import com.fundquest.digitalbanking.models.enumeration.converter.SessionTypeConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@Table(name = "registration_sessions")
@EqualsAndHashCode(callSuper = false)
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE registration_sessions SET deleted = true WHERE id=? AND version=?")
public class RegistrationSession extends BaseEntity {

  @NotNull @Column(unique = true, nullable = false, length = 26)
  private String sessionReference;

  @NotNull @Column(nullable = false, length = 15)
  private String phoneNumber;

  @NotNull @Convert(converter = RegistrationStepConverter.class)
  @Column(nullable = false, name = "current_step")
  private RegistrationStep currentStep;

  @NotNull @Convert(converter = SessionStatusConverter.class)
  @Column(nullable = false)
  private SessionStatus status = SessionStatus.IN_PROGRESS;

  @NotNull @Column(nullable = false)
  private OffsetDateTime expiresAt;

  @Column(length = 11)
  private String bvn;

  @Column(length = 11)
  private String nin;

  @Convert(converter = IdentityTypeConverter.class)
  @Column(name = "identity_type", length = 10)
  private IdentityType identityType;

  @Convert(converter = AccountPurposeConverter.class)
  @Column(name = "account_purpose", length = 20)
  private AccountPurpose accountPurpose;

  @Column(name = "account_purpose_other", length = 255)
  private String accountPurposeOther;

  @Column(name = "otp_verified", nullable = false)
  private Boolean otpVerified = false;

  @Column(name = "password_set", nullable = false)
  private Boolean passwordSet = false;

  @Column(name = "identity_verified", nullable = false)
  private Boolean identityVerified = false;

  @Column(name = "identity_confirmed", nullable = false)
  private Boolean identityConfirmed = false;

  @Column(name = "selfie_verified", nullable = false)
  private Boolean selfieVerified = false;

  @Column(name = "transaction_pin_set", nullable = false)
  private Boolean transactionPinSet = false;

  @Column(name = "dashboard_access_granted", nullable = false)
  private Boolean dashboardAccessGranted = false;

  @Column(name = "email_captured", nullable = false)
  private Boolean emailCaptured = false;

  @Column(name = "email_otp_verified", nullable = false)
  private Boolean emailOtpVerified = false;

  @Column(name = "user_id", length = 26)
  private String userId; // For partial user creation

  @NotNull @Convert(converter = SessionTypeConverter.class)
  @Column(name = "session_type", nullable = false, length = 30)
  private SessionType sessionType = SessionType.NEW_CUSTOMER;

  public boolean isExpired() {
    return OffsetDateTime.now().isAfter(expiresAt);
  }

  public boolean canProceedToStep(RegistrationStep requestedStep) {
    if (isExpired()) {
      return false;
    }

    return switch (requestedStep) {
      case PHONE_NUMBER_ENTRY -> true;

      case OTP_VERIFICATION -> currentStep == RegistrationStep.PHONE_NUMBER_ENTRY;

      case ACCOUNT_PURPOSE ->
          (currentStep == RegistrationStep.OTP_VERIFICATION
                  || currentStep == RegistrationStep.ACCOUNT_PURPOSE)
              && otpVerified;

      case PASSWORD_SETUP ->
          currentStep == RegistrationStep.ACCOUNT_PURPOSE && accountPurpose != null;

      case EMAIL_CAPTURE ->
          (currentStep == RegistrationStep.PASSWORD_SETUP && passwordSet)
              || (currentStep == RegistrationStep.EMAIL_CAPTURE && passwordSet)
              || (currentStep == RegistrationStep.EMAIL_OTP_VERIFICATION && emailCaptured)
              || (dashboardAccessGranted
                  && currentStep.ordinal() >= RegistrationStep.PASSWORD_SETUP.ordinal());

      case EMAIL_OTP_VERIFICATION ->
          (currentStep == RegistrationStep.EMAIL_CAPTURE && emailCaptured)
              || (currentStep == RegistrationStep.EMAIL_OTP_VERIFICATION && emailCaptured);

      case IDENTITY_VERIFICATION ->
          (currentStep == RegistrationStep.EMAIL_OTP_VERIFICATION && emailOtpVerified)
              || (currentStep == RegistrationStep.IDENTITY_VERIFICATION && emailOtpVerified);

      case IDENTITY_CONFIRMATION ->
          (currentStep == RegistrationStep.IDENTITY_VERIFICATION && identityVerified)
              || (currentStep == RegistrationStep.IDENTITY_CONFIRMATION && identityVerified);

      case SELFIE_VERIFICATION ->
          (currentStep == RegistrationStep.IDENTITY_CONFIRMATION && identityConfirmed)
              || (currentStep == RegistrationStep.SELFIE_VERIFICATION && identityConfirmed);

      case TRANSACTION_PIN_SETUP ->
          (currentStep == RegistrationStep.SELFIE_VERIFICATION && selfieVerified)
              || (currentStep == RegistrationStep.TRANSACTION_PIN_SETUP && selfieVerified);

      case ACCOUNT_CREATION ->
          (currentStep == RegistrationStep.TRANSACTION_PIN_SETUP && transactionPinSet)
              || (currentStep == RegistrationStep.ACCOUNT_CREATION && transactionPinSet);

      case COMPLETED -> currentStep == RegistrationStep.ACCOUNT_CREATION;

        // Existing customer flow
      case EXISTING_CUSTOMER_OTP_VERIFICATION -> currentStep == RegistrationStep.PHONE_NUMBER_ENTRY;

      case EXISTING_CUSTOMER_PASSWORD_SETUP ->
          currentStep == RegistrationStep.EXISTING_CUSTOMER_OTP_VERIFICATION && otpVerified;

      case EXISTING_CUSTOMER_TRANSACTION_PIN_SETUP ->
          currentStep == RegistrationStep.EXISTING_CUSTOMER_PASSWORD_SETUP && passwordSet;
    };
  }

  public AccountType resolveAccountType() {
    return accountPurpose != null ? accountPurpose.toAccountType() : AccountType.QUEST_PAY;
  }

  public boolean canAccessDashboard() {
    // User can access dashboard after setting password
    return otpVerified && passwordSet;
  }
}

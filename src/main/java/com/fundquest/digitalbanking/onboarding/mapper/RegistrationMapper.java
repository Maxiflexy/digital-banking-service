package com.fundquest.digitalbanking.onboarding.mapper;

import com.fundquest.digitalbanking.identityverification.dto.response.IdentityVerificationResponse;
import com.fundquest.digitalbanking.kafka.dto.AccountCreationRequestedEvent;
import com.fundquest.digitalbanking.kafka.dto.CustomerOnboardedEvent;
import com.fundquest.digitalbanking.kafka.dto.ExistingCustomerAccountRequestedEvent;
import com.fundquest.digitalbanking.models.entity.RegistrationSession;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.enumeration.*;
import com.fundquest.digitalbanking.models.enumeration.AccountType;
import com.fundquest.digitalbanking.onboarding.dto.request.DeviceInfo;
import com.fundquest.digitalbanking.onboarding.dto.request.ExistingCustomerCacheData;
import com.fundquest.digitalbanking.onboarding.dto.response.*;
import com.middleware.cba.client.generated.model.CreateCustomerRequest;
import com.middleware.cba.client.generated.model.CustomerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RegistrationMapper {

  private final PasswordEncoder passwordEncoder;
  private static final String BANK_NAME = "FundQuest Microfinance Bank";

  public OnboardingIdentityVerificationResponse toOnboardingIdentityVerificationResponse(
      String sessionReference,
      IdentityType identityType,
      IdentityVerificationResponse.BvnDetails bvnDetails) {

    return OnboardingIdentityVerificationResponse.builder()
        .sessionReference(sessionReference)
        .identityType(identityType.name())
        .firstName(bvnDetails.getFirstName())
        .middleName(bvnDetails.getMiddleName())
        .lastName(bvnDetails.getLastName())
        .dateOfBirth(bvnDetails.getDateOfBirth())
        .gender(bvnDetails.getGender())
        .identityNumber(bvnDetails.getBvn())
        .message("BVN verified successfully. Please confirm your details.")
        .nextStep("IDENTITY_CONFIRMATION")
        .build();
  }

  public OnboardingIdentityVerificationResponse toOnboardingIdentityVerificationResponse(
      String sessionReference,
      IdentityType identityType,
      IdentityVerificationResponse.NinDetails ninDetails) {

    return OnboardingIdentityVerificationResponse.builder()
        .sessionReference(sessionReference)
        .identityType(identityType.name())
        .firstName(ninDetails.getFirstName())
        .middleName(ninDetails.getMiddleName())
        .lastName(ninDetails.getLastName())
        .dateOfBirth(ninDetails.getDateOfBirth())
        .gender(ninDetails.getGender())
        .identityNumber(ninDetails.getNin())
        .message("NIN verified successfully. Please confirm your details.")
        .nextStep("IDENTITY_CONFIRMATION")
        .build();
  }

  public void updateUserWithIdentityDetails(
      User user, IdentityVerificationResponse.BvnDetails bvnDetails, RegistrationSession session) {

    user.setBvn(session.getBvn());
    user.setFirstName(bvnDetails.getFirstName());
    user.setLastName(bvnDetails.getLastName());
    user.setMiddleName(bvnDetails.getMiddleName());
    user.setDateOfBirth(bvnDetails.getDateOfBirth());
    user.setGender(parseGender(bvnDetails.getGender()));
    user.setNationality(bvnDetails.getNationality());
    user.setStateOfOrigin(bvnDetails.getStateOfOrigin());
    user.setLgaOfOrigin(bvnDetails.getLgaOfOrigin());
    String nin = bvnDetails.getNin();
    user.setNin(nin != null && !nin.isBlank() ? nin : null);
    user.setStatus(UserStatus.ACTIVE);
    user.setBvnVerified(true);
    user.setEmailVerified(false);
  }

  public void updateUserWithIdentityDetails(
      User user, IdentityVerificationResponse.NinDetails ninDetails, RegistrationSession session) {

    user.setNin(session.getNin());
    user.setFirstName(ninDetails.getFirstName());
    user.setLastName(ninDetails.getLastName());
    user.setMiddleName(ninDetails.getMiddleName());
    user.setDateOfBirth(ninDetails.getDateOfBirth());
    user.setGender(parseGender(ninDetails.getGender()));
    user.setNationality(ninDetails.getNationality());
    user.setStateOfOrigin(ninDetails.getStateOfOrigin());
    user.setLgaOfOrigin(ninDetails.getLgaOfOrigin());
    user.setStatus(UserStatus.ACTIVE);
    user.setNinVerified(true);
    user.setEmailVerified(false);
  }

  public AccountCreationResponse toAccountCreationResponse(
      User user, String accessToken, String sessionReference) {

    return AccountCreationResponse.builder()
        .userId(user.getId())
        .sessionReference(sessionReference)
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .middleName(user.getMiddleName())
        .phoneNumber(user.getPhoneNumber())
        .dateOfBirth(user.getDateOfBirth())
        .accountDetails(
            AccountCreationResponse.AccountDetails.builder()
                .accountId("N/A")
                .accountNumber("N/A")
                .accountName(buildAccountName(user))
                .tier(AccountTier.TIER_1.name())
                .bankName(BANK_NAME)
                .build())
        .accessToken(accessToken)
        .tokenType("Bearer")
        .message("Account created successfully. Welcome to FundQuest!")
        .build();
  }

  public SelfieVerificationResponse toSelfieVerificationResponse(
      String sessionReference, User user, String accessToken) {

    return SelfieVerificationResponse.builder()
        .sessionReference(sessionReference)
        .message("Facial verification successful. Account setup in progress.")
        .verified(true)
        .nextStep("TRANSACTION_PIN_SETUP")
        .userId(user.getId())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .middleName(user.getMiddleName())
        .phoneNumber(user.getPhoneNumber())
        .dateOfBirth(user.getDateOfBirth())
        .accountDetails(
            SelfieVerificationResponse.AccountDetails.builder()
                .accountId("N/A")
                .accountNumber("N/A")
                .accountName(buildAccountName(user))
                .tier(AccountTier.TIER_1.name())
                .bankName(BANK_NAME)
                .build())
        .accessToken(accessToken)
        .tokenType("Bearer")
        .build();
  }

  public CreateCustomerRequest toCreateCustomerRequest(User user) {
    CreateCustomerRequest request = new CreateCustomerRequest();
    request.setFirstName(user.getFirstName());
    request.setMiddleName(user.getMiddleName());
    request.setLastName(user.getLastName());
    request.setGender(user.getGender() != null ? user.getGender().name() : null);
    request.setDateOfBirth(user.getDateOfBirth() != null ? user.getDateOfBirth().toString() : null);
    request.setMobileNumber(user.getPhoneNumber());
    request.setBvn(user.getBvn());
    request.setNin(user.getNin());
    request.setEmail(user.getEmail());
    return request;
  }

  public AccountCreationRequestedEvent toAccountCreationRequestedEvent(
      User user, CustomerResponse cbaCustomer, AccountType accountType) {
    return AccountCreationRequestedEvent.builder()
        .userId(user.getId())
        .cbaCustomerId(cbaCustomer.getCustomerId())
        .cbaCustomerCode(cbaCustomer.getCustomerCode())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .middleName(user.getMiddleName())
        .phoneNumber(user.getPhoneNumber())
        .accountType(accountType.name())
        .build();
  }

  public CustomerOnboardedEvent toCustomerOnboardedEvent(User user, DeviceInfo deviceInfo) {
    String fullName =
        ((user.getFirstName() != null ? user.getFirstName() : "")
                + " "
                + (user.getLastName() != null ? user.getLastName() : ""))
            .trim();
    String verificationMethod =
        Boolean.TRUE.equals(user.getBvnVerified())
            ? "BVN"
            : Boolean.TRUE.equals(user.getNinVerified()) ? "NIN" : null;
    return CustomerOnboardedEvent.builder()
        .userId(user.getId())
        .customerName(fullName.isEmpty() ? "N/A" : fullName)
        .email(user.getEmail() != null ? user.getEmail() : "N/A")
        .accountNumber("N/A")
        .phoneNumber(user.getPhoneNumber())
        .tierLevel("TIER_1")
        .dateOnboarded(user.getCreatedAt())
        .status(user.getStatus() != null ? user.getStatus().name() : null)
        .clientType(deviceInfo != null ? deviceInfo.getClientType() : null)
        .deviceType(deviceInfo != null ? deviceInfo.getDeviceType() : null)
        .deviceName(deviceInfo != null ? deviceInfo.getDeviceName() : null)
        .osName(deviceInfo != null ? deviceInfo.getOsName() : null)
        .osVersion(deviceInfo != null ? deviceInfo.getOsVersion() : null)
        .bvn(user.getBvn())
        .nin(user.getNin())
        .gender(user.getGender() != null ? user.getGender().name() : null)
        .dateOfBirth(user.getDateOfBirth())
        .verificationMethod(verificationMethod)
        .cbaCustomerId(user.getCbaCustomerId())
        .cbaCustomerCode(user.getCbaCustomerCode())
        .build();
  }

  public ExistingCustomerAccountRequestedEvent toExistingCustomerAccountRequestedEvent(
      User user, String accountNumber, DeviceInfo deviceInfo) {
    return ExistingCustomerAccountRequestedEvent.builder()
        .userId(user.getId())
        .accountNumber(accountNumber)
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .phoneNumber(user.getPhoneNumber())
        .clientType(deviceInfo != null ? deviceInfo.getClientType() : null)
        .deviceType(deviceInfo != null ? deviceInfo.getDeviceType() : null)
        .deviceName(deviceInfo != null ? deviceInfo.getDeviceName() : null)
        .osName(deviceInfo != null ? deviceInfo.getOsName() : null)
        .osVersion(deviceInfo != null ? deviceInfo.getOsVersion() : null)
        .build();
  }

  public User toExistingCustomerUser(ExistingCustomerCacheData cacheData) {

    User user = new User();
    user.setCbaCustomerId(cacheData.getCbaCustomerId());
    user.setCbaCustomerCode(cacheData.getCbaCustomerCode());
    user.setFirstName(cacheData.getFirstName());
    user.setLastName(cacheData.getLastName());
    user.setPhoneNumber(cacheData.getPhoneNumber());
    user.setPhoneVerified(true);

    String bvn = cacheData.getBvn();
    if (bvn != null && !bvn.isBlank()) {
      user.setBvn(bvn);
      user.setBvnVerified(true);
    }

    String nin = cacheData.getNin();
    if (nin != null && !nin.isBlank()) {
      user.setNin(nin);
      user.setNinVerified(true);
    }

    return user;
  }

  public ExistingCustomerAccountCreationResponse toExistingCustomerAccountCreationResponse(
      User user, String accessToken, String message) {

    return ExistingCustomerAccountCreationResponse.builder()
        .userId(user.getId())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .accountNumber("N/A")
        .accountName(buildAccountName(user))
        .tier(AccountTier.TIER_1.name())
        .accessToken(accessToken)
        .tokenType("Bearer")
        .message(message)
        .build();
  }

  private String buildAccountName(User user) {
    StringBuilder nameBuilder = new StringBuilder();

    if (user.getFirstName() != null) {
      nameBuilder.append(user.getFirstName().trim());
    }

    if (user.getMiddleName() != null && !user.getMiddleName().trim().isEmpty()) {
      if (!nameBuilder.isEmpty()) {
        nameBuilder.append(" ");
      }
      nameBuilder.append(user.getMiddleName().trim());
    }

    if (user.getLastName() != null) {
      if (!nameBuilder.isEmpty()) {
        nameBuilder.append(" ");
      }
      nameBuilder.append(user.getLastName().trim());
    }

    return nameBuilder.toString().toUpperCase();
  }

  private Gender parseGender(String genderString) {
    if (genderString == null) {
      return null;
    }

    String normalized = genderString.trim().toUpperCase();

    try {
      return Gender.valueOf(normalized);
    } catch (IllegalArgumentException e) {
      // Handle "M" or "F" or "Male"/"Female" formats
      if (normalized.startsWith("M") || normalized.contains("MALE")) {
        return Gender.MALE;
      } else if (normalized.startsWith("F") || normalized.contains("FEMALE")) {
        return Gender.FEMALE;
      }
      return null;
    }
  }
}

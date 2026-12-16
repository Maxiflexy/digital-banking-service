package com.fundquest.digitalbanking.onboarding.mapper;

import static com.fundquest.digitalbanking.common.constant.AppConstants.STEP_ACCOUNT_PURPOSE;
import static com.fundquest.digitalbanking.common.constant.AppConstants.STEP_TRANSACTION_PIN_SETUP;
import static com.fundquest.digitalbanking.common.constant.AppConstants.TOKEN_TYPE_BEARER;

import com.fundquest.digitalbanking.kafka.dto.CustomerLoginEvent;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.onboarding.dto.request.DeviceInfo;
import com.fundquest.digitalbanking.onboarding.dto.response.DeviceVerificationResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.LoginResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.LogoutResponse;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthMapper {

  public CustomerLoginEvent toCustomerLoginEvent(User user, DeviceInfo deviceInfo) {
    return CustomerLoginEvent.builder()
        .userId(user.getId())
        .eventType("LOGIN")
        .deviceId(deviceInfo != null ? deviceInfo.getDeviceId() : null)
        .deviceName(deviceInfo != null ? deviceInfo.getDeviceName() : null)
        .osName(deviceInfo != null ? deviceInfo.getOsName() : null)
        .osVersion(deviceInfo != null ? deviceInfo.getOsVersion() : null)
        .ipAddress(deviceInfo != null ? deviceInfo.getIpAddress() : null)
        .occurredAt(OffsetDateTime.now())
        .build();
  }

  public CustomerLoginEvent toCustomerLogoutEvent(String userId) {
    return CustomerLoginEvent.builder()
        .userId(userId)
        .eventType("LOGOUT")
        .occurredAt(OffsetDateTime.now())
        .build();
  }

  public LoginResponse toLoginResponse(
      User user,
      String accessToken,
      long expiresIn,
      String refreshToken,
      long refreshTokenExpiresIn) {

    return LoginResponse.builder()
        .userId(user.getId())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .phoneNumber(user.getPhoneNumber())
        .dateOfBirth(user.getDateOfBirth())
        .accountDetails(null)
        .accessToken(accessToken)
        .tokenType(TOKEN_TYPE_BEARER)
        .expiresIn(expiresIn)
        .refreshToken(refreshToken)
        .refreshTokenExpiresIn(refreshTokenExpiresIn)
        .requiresDeviceVerification(false)
        .sessionReference(null)
        .onboardingComplete(user.getOnboardingComplete())
        .nextStep(backofficeNextStep(user))
        .build();
  }

  public LoginResponse toLoginResponseWithDeviceVerification(
      User user, String verificationSessionReference) {

    return LoginResponse.builder()
        .userId(user.getId())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .phoneNumber(user.getPhoneNumber())
        .dateOfBirth(user.getDateOfBirth())
        .accountDetails(null)
        .accessToken(null)
        .tokenType(null)
        .expiresIn(null)
        .requiresDeviceVerification(true)
        .sessionReference(verificationSessionReference)
        .onboardingComplete(user.getOnboardingComplete())
        .build();
  }

  public DeviceVerificationResponse toDeviceVerificationResponse(
      User user,
      String accessToken,
      Long expiresIn,
      String refreshToken,
      long refreshTokenExpiresIn) {
    return DeviceVerificationResponse.builder()
        .message("Device verified successfully")
        .userId(user.getId())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .phoneNumber(user.getPhoneNumber())
        .dateOfBirth(user.getDateOfBirth())
        .accountDetails(null)
        .accessToken(accessToken)
        .tokenType(TOKEN_TYPE_BEARER)
        .expiresIn(expiresIn)
        .refreshToken(refreshToken)
        .refreshTokenExpiresIn(refreshTokenExpiresIn)
        .build();
  }

  public LogoutResponse toLogoutResponse(String message) {
    return LogoutResponse.builder().message(message).success(true).build();
  }

  private String backofficeNextStep(User user) {
    if (!user.isAwaitingBackofficeOnboarding()) {
      return null;
    }
    return user.getTransactionPin() == null ? STEP_TRANSACTION_PIN_SETUP : STEP_ACCOUNT_PURPOSE;
  }
}

/*
2026-05-11T06:38:14.460Z  INFO 1 --- [fundquest-digital-banking] [   scheduling-1] c.f.d.i.s.InvestmentStatusSyncScheduler  : Running investment status sync
2026-05-11T06:38:14.498Z DEBUG 1 --- [fundquest-digital-banking] [   scheduling-1] c.f.d.g.impl.CbaInvestmentGatewayImpl    : Fetching money market trail for cpId=10000007
2026-05-11T06:38:14.548Z  WARN 1 --- [fundquest-digital-banking] [   scheduling-1] c.f.d.i.service.InvestmentService        : Status sync failed for investmentId=01KR6JNSSVN65F5NSVKA1T2DT3: [502] during [GET] to [http://cba-middleware/api/cba/investments/money-market/10000007/trail] [CbaMiddlewareClient#getMoneyMarketTrail(String)]: [{
  "status" : "ERROR",
  "message" : "Unexpected character ('<' (code 60)): expected a valid value (JSON String, Number, Array, Object or token 'null', 'true' or 'false')\n at [Source: REDACTED (`Str... (37403 bytes)]
You're using Lens Personal (for individuals or companies with < $10M annual revenue or funding)
 */

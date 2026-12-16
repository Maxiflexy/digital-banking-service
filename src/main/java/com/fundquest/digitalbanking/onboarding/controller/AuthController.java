package com.fundquest.digitalbanking.onboarding.controller;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.AUTHORIZATION_TOKEN_EMPTY;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.MSG_AUTHORIZATION_TOKEN_EMPTY;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.common.ratelimiter.RateLimiter;
import com.fundquest.digitalbanking.exception.AuthenticationException;
import com.fundquest.digitalbanking.onboarding.dto.request.BiometricLoginRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.DeviceVerificationRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.InitiateDeviceVerificationRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.InitiatePasswordRecoveryRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.LoginRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.ResendPasswordRecoveryOtpRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.ResetPasswordRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.SetupPasscodeRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.ValidatePinRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.VerifyPasswordRecoveryOtpRequest;
import com.fundquest.digitalbanking.onboarding.dto.response.DeviceVerificationResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.InitiateDeviceVerificationResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.InitiatePasswordRecoveryResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.LoginResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.LogoutResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.RefreshTokenResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.ResendPasswordRecoveryOtpResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.ResetPasswordResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.RevokeBiometricResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.SetupBiometricResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.SetupPasscodeResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.ValidatePinResponse;
import com.fundquest.digitalbanking.onboarding.dto.response.VerifyPasswordRecoveryOtpResponse;
import com.fundquest.digitalbanking.onboarding.service.AuthService;
import com.fundquest.digitalbanking.onboarding.service.BiometricService;
import com.fundquest.digitalbanking.onboarding.service.PinValidationService;
import com.fundquest.digitalbanking.util.ClientHelper;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(AUTH_BASE_PATH)
@Tag(name = TAG_AUTHENTICATION, description = TAG_AUTH_DESCRIPTION)
public class AuthController {

  private final AuthService authService;
  private final BiometricService biometricService;
  private final PinValidationService pinValidationService;

  @PostMapping(LOGIN_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_LOGIN)
  @Operation(summary = OP_LOGIN_SUMMARY, description = OP_LOGIN_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<LoginResponse>> login(
      @Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {

    LoginResponse loginResponse = authService.login(request, httpRequest);

    String message =
        loginResponse.getRequiresDeviceVerification() ? MSG_NEW_DEVICE_DETECTED : MSG_LOGIN_SUCCESS;

    String description =
        loginResponse.getRequiresDeviceVerification()
            ? MSG_CHOOSE_DEVICE_REGISTRATION
            : MSG_LOGIN_WELCOME;

    ApiResponseJson<LoginResponse> apiResponse =
        ClientHelper.buildResponse(message, description, loginResponse, true);

    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(INITIATE_DEVICE_VERIFICATION_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_INITIATE_DEVICE_VERIFICATION)
  @Operation(
      summary = OP_INITIATE_DEVICE_VERIFICATION_SUMMARY,
      description = OP_INITIATE_DEVICE_VERIFICATION_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<InitiateDeviceVerificationResponse>>
      initiateDeviceVerification(@Valid @RequestBody InitiateDeviceVerificationRequest request) {

    InitiateDeviceVerificationResponse response = authService.initiateDeviceVerification(request);

    ApiResponseJson<InitiateDeviceVerificationResponse> apiResponse =
        ClientHelper.buildResponse(
            MSG_VERIFICATION_CODE_SENT, MSG_VERIFICATION_CODE_SENT_DESC, response, true);

    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(VERIFY_DEVICE_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_VERIFY_DEVICE)
  @Operation(summary = OP_VERIFY_DEVICE_SUMMARY, description = OP_VERIFY_DEVICE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<DeviceVerificationResponse>> verifyDevice(
      @Valid @RequestBody DeviceVerificationRequest request) {

    DeviceVerificationResponse response = authService.verifyDeviceAndLogin(request);

    ApiResponseJson<DeviceVerificationResponse> apiResponse =
        ClientHelper.buildResponse(MSG_DEVICE_VERIFIED, MSG_ACCESS_ACCOUNT, response, true);

    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(REFRESH_TOKEN_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_REFRESH_TOKEN)
  @Operation(summary = OP_REFRESH_TOKEN_SUMMARY, description = OP_REFRESH_TOKEN_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<RefreshTokenResponse>> refresh(
      @RequestHeader(value = AUTHORIZATION_HEADER) String authHeader) {

    RefreshTokenResponse response = authService.refresh(authHeader);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_TOKEN_REFRESHED, MSG_TOKEN_REFRESHED_DESC, response, true));
  }

  @PostMapping(LOGOUT_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_LOGOUT)
  @SecurityRequirement(name = SECURITY_SCHEME_BEARER)
  @Operation(summary = OP_LOGOUT_SUMMARY, description = OP_LOGOUT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<LogoutResponse>> logout(
      @RequestHeader(value = AUTHORIZATION_HEADER) String authHeader) {

    if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
      throw new AuthenticationException(MSG_AUTHORIZATION_TOKEN_EMPTY, AUTHORIZATION_TOKEN_EMPTY);
    }

    String token = authHeader.substring(BEARER_PREFIX.length());

    LogoutResponse logoutResponse = authService.logout(token);

    ApiResponseJson<LogoutResponse> apiResponse =
        ClientHelper.buildResponse(
            MSG_LOGOUT_SUCCESS, MSG_LOGOUT_CONFIRMATION, logoutResponse, true);

    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(INITIATE_PASSWORD_RECOVERY_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_INITIATE_PASSWORD_RECOVERY)
  @Operation(
      summary = OP_INITIATE_PASSWORD_RECOVERY_SUMMARY,
      description = OP_INITIATE_PASSWORD_RECOVERY_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<InitiatePasswordRecoveryResponse>> initiatePasswordRecovery(
      @Valid @RequestBody InitiatePasswordRecoveryRequest request) {

    InitiatePasswordRecoveryResponse response = authService.initiatePasswordRecovery(request);

    ApiResponseJson<InitiatePasswordRecoveryResponse> apiResponse =
        ClientHelper.buildResponse(
            MSG_PASSWORD_RECOVERY_OTP_SENT, MSG_PASSWORD_RECOVERY_OTP_SENT_DESC, response, true);

    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(RESEND_PASSWORD_RECOVERY_OTP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_RESEND_PASSWORD_RECOVERY_OTP)
  @Operation(
      summary = OP_RESEND_PASSWORD_RECOVERY_OTP_SUMMARY,
      description = OP_RESEND_PASSWORD_RECOVERY_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ResendPasswordRecoveryOtpResponse>>
      resendPasswordRecoveryOtp(@Valid @RequestBody ResendPasswordRecoveryOtpRequest request) {

    ResendPasswordRecoveryOtpResponse response = authService.resendPasswordRecoveryOtp(request);

    ApiResponseJson<ResendPasswordRecoveryOtpResponse> apiResponse =
        ClientHelper.buildResponse(
            MSG_PASSWORD_RECOVERY_OTP_RESENT,
            MSG_PASSWORD_RECOVERY_OTP_RESENT_DESC,
            response,
            true);

    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(VERIFY_PASSWORD_RECOVERY_OTP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_VERIFY_PASSWORD_RECOVERY_OTP)
  @Operation(
      summary = OP_VERIFY_PASSWORD_RECOVERY_OTP_SUMMARY,
      description = OP_VERIFY_PASSWORD_RECOVERY_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<VerifyPasswordRecoveryOtpResponse>>
      verifyPasswordRecoveryOtp(@Valid @RequestBody VerifyPasswordRecoveryOtpRequest request) {

    VerifyPasswordRecoveryOtpResponse response = authService.verifyPasswordRecoveryOtp(request);

    ApiResponseJson<VerifyPasswordRecoveryOtpResponse> apiResponse =
        ClientHelper.buildResponse(
            MSG_PASSWORD_RECOVERY_OTP_VERIFIED,
            MSG_PASSWORD_RECOVERY_OTP_VERIFIED_DESC,
            response,
            true);

    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(RESET_PASSWORD_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_RESET_PASSWORD)
  @Operation(summary = OP_RESET_PASSWORD_SUMMARY, description = OP_RESET_PASSWORD_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ResetPasswordResponse>> resetPassword(
      @Valid @RequestBody ResetPasswordRequest request) {

    ResetPasswordResponse response = authService.resetPassword(request);

    ApiResponseJson<ResetPasswordResponse> apiResponse =
        ClientHelper.buildResponse(
            MSG_PASSWORD_RESET_SUCCESS, MSG_PASSWORD_RESET_SUCCESS_DESC, response, true);

    return ResponseEntity.ok(apiResponse);
  }

  @PostMapping(BIOMETRIC_SETUP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_BIOMETRIC_SETUP)
  @SecurityRequirement(name = SECURITY_SCHEME_BEARER)
  @Operation(summary = OP_BIOMETRIC_SETUP_SUMMARY, description = OP_BIOMETRIC_SETUP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<SetupBiometricResponse>> setupBiometric(
      HttpServletRequest httpRequest) {

    SetupBiometricResponse response = biometricService.setupBiometric(httpRequest);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_BIOMETRIC_SETUP_SUCCESS, MSG_BIOMETRIC_SETUP_SUCCESS_DESC, response, true));
  }

  @PostMapping(BIOMETRIC_LOGIN_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_BIOMETRIC_LOGIN)
  @Operation(summary = OP_BIOMETRIC_LOGIN_SUMMARY, description = OP_BIOMETRIC_LOGIN_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<LoginResponse>> biometricLogin(
      @Valid @RequestBody BiometricLoginRequest request, HttpServletRequest httpRequest) {

    LoginResponse response = biometricService.biometricLogin(request, httpRequest);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_BIOMETRIC_LOGIN_SUCCESS, "", response, true));
  }

  @PostMapping(BIOMETRIC_REVOKE_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_BIOMETRIC_REVOKE)
  @SecurityRequirement(name = SECURITY_SCHEME_BEARER)
  @Operation(summary = OP_BIOMETRIC_REVOKE_SUMMARY, description = OP_BIOMETRIC_REVOKE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<RevokeBiometricResponse>> revokeBiometric() {

    RevokeBiometricResponse response = biometricService.revokeBiometric();

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_BIOMETRIC_REVOKE_SUCCESS, "", response, true));
  }

  @PostMapping(VALIDATE_PIN_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_VALIDATE_PIN)
  @SecurityRequirement(name = SECURITY_SCHEME_BEARER)
  @Operation(summary = OP_VALIDATE_PIN_SUMMARY, description = OP_VALIDATE_PIN_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ValidatePinResponse>> validatePin(
      @Valid @RequestBody ValidatePinRequest request, HttpServletRequest httpRequest) {

    ValidatePinResponse response = pinValidationService.validatePin(request, httpRequest);

    return ResponseEntity.ok(ClientHelper.buildResponse(MSG_PIN_VALIDATED, "", response, true));
  }

  @PostMapping(PASSCODE_SETUP_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_PASSCODE_SETUP)
  @SecurityRequirement(name = SECURITY_SCHEME_BEARER)
  @Operation(summary = OP_PASSCODE_SETUP_SUMMARY, description = OP_PASSCODE_SETUP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<SetupPasscodeResponse>> setupPasscode(
      @Valid @RequestBody SetupPasscodeRequest request) {

    SetupPasscodeResponse response = authService.setupPasscode(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_PASSCODE_SETUP_SUCCESS, MSG_PASSCODE_SETUP_SUCCESS_DESC, response, true));
  }

  @Hidden
  @DeleteMapping(UNLOCK_ACCOUNT_TEST_ENDPOINT)
  public ResponseEntity<ApiResponseJson<Void>> unlockAccount(@PathVariable String userId) {
    authService.unlockAccount(userId);
    return ResponseEntity.ok(
        ClientHelper.buildResponse("Account unlocked successfully", "", null, true));
  }
}

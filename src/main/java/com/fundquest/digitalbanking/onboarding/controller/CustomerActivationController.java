package com.fundquest.digitalbanking.onboarding.controller;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.common.ratelimiter.RateLimiter;
import com.fundquest.digitalbanking.onboarding.dto.request.BackofficeAccountPurposeRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.BackofficeOtpVerificationRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.BackofficePasswordSetupRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.BackofficeResendOtpRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.BackofficeTransactionPinRequest;
import com.fundquest.digitalbanking.onboarding.dto.request.CustomerActivationStartRequest;
import com.fundquest.digitalbanking.onboarding.dto.response.BackofficeOnboardingResponse;
import com.fundquest.digitalbanking.onboarding.service.BackofficeOnboardingService;
import com.fundquest.digitalbanking.util.ClientHelper;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(CUSTOMER_ACTIVATION_BASE_PATH)
@Tag(name = "Customer Activation")
public class CustomerActivationController {

  private final BackofficeOnboardingService onboardingService;

  @PostMapping("/start")
  @RateLimiter(name = RATE_LIMITER_EXISTING_CUSTOMER)
  public ResponseEntity<ApiResponseJson<BackofficeOnboardingResponse>> start(
      @Valid @RequestBody CustomerActivationStartRequest request) {
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_OTP_SENT_BACKOFFICE, "", onboardingService.start(request.getEmail()), true));
  }

  @PostMapping("/resend-otp")
  @RateLimiter(name = RATE_LIMITER_EXISTING_CUSTOMER_RESEND_OTP)
  public ResponseEntity<ApiResponseJson<BackofficeOnboardingResponse>> resendOtp(
      @Valid @RequestBody BackofficeResendOtpRequest request) {
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_OTP_RESENT, "", onboardingService.resendOtp(request.getSessionReference()), true));
  }

  @PostMapping("/verify-otp")
  @RateLimiter(name = RATE_LIMITER_EXISTING_CUSTOMER_VERIFY_OTP)
  public ResponseEntity<ApiResponseJson<BackofficeOnboardingResponse>> verifyOtp(
      @Valid @RequestBody BackofficeOtpVerificationRequest request) {
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_OTP_VERIFIED,
            "",
            onboardingService.verifyOtp(request.getSessionReference(), request.getOtp()),
            true));
  }

  @PostMapping("/password")
  @RateLimiter(name = RATE_LIMITER_EXISTING_CUSTOMER_PASSWORD_SETUP)
  public ResponseEntity<ApiResponseJson<BackofficeOnboardingResponse>> setupPassword(
      @Valid @RequestBody BackofficePasswordSetupRequest request, HttpServletRequest httpRequest) {
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_PASSWORD_SET, "", onboardingService.setupPassword(request, httpRequest), true));
  }

  @PostMapping(CUSTOMER_ACTIVATION_PIN_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_EXISTING_CUSTOMER_TRANSACTION_PIN)
  public ResponseEntity<ApiResponseJson<BackofficeOnboardingResponse>> setupTransactionPin(
      @Valid @RequestBody BackofficeTransactionPinRequest request) {
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_TRANSACTION_PIN_SAVED, "", onboardingService.setupTransactionPin(request), true));
  }

  @PostMapping(CUSTOMER_ACTIVATION_PURPOSE_ENDPOINT)
  public ResponseEntity<ApiResponseJson<BackofficeOnboardingResponse>> submitAccountPurpose(
      @Valid @RequestBody BackofficeAccountPurposeRequest request, HttpServletRequest httpRequest) {
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_ACCOUNT_PURPOSE_SAVED,
            "",
            onboardingService.submitAccountPurpose(request, httpRequest),
            true));
  }
}

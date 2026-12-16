package com.fundquest.digitalbanking.usermanagement.controller;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.common.ratelimiter.RateLimiter;
import com.fundquest.digitalbanking.usermanagement.dto.request.ChangeAddressDocumentRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ChangeAddressRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ConfirmChangeEmailRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ConfirmChangePasswordRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ConfirmChangePhoneRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ConfirmChangePinRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ForgotPinConfirmRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ForgotPinResendOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ForgotPinVerifyOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.InitiateChangeEmailRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.InitiateChangePhoneRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.LogoutDeviceRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.NotificationPreferencesRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ResendChangeEmailOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ResendChangePasswordOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ResendChangePhoneOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.VerifyChangeEmailOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.VerifyChangePasswordOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.VerifyChangePhoneOtpRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.VerifyOldPinRequest;
import com.fundquest.digitalbanking.usermanagement.dto.response.DeviceSessionResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.ForgotPinInitiateResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.ForgotPinVerifyOtpResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.InitiateChangeEmailResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.InitiateChangePasswordResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.InitiateChangePhoneResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.ManageDevicesResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.UserProfileResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.UserProfileResponse.Notifications;
import com.fundquest.digitalbanking.usermanagement.dto.response.VerifyChangeEmailOtpResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.VerifyChangePasswordOtpResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.VerifyChangePhoneOtpResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.VerifyOldPinResponse;
import com.fundquest.digitalbanking.usermanagement.service.AddressChangeService;
import com.fundquest.digitalbanking.usermanagement.service.UserService;
import com.fundquest.digitalbanking.util.ClientHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(USER_MANAGEMENT_BASE_PATH)
@Tag(name = TAG_USER_MANAGEMENT, description = TAG_USER_MANAGEMENT_DESCRIPTION)
public class UserManagementController {

  private final UserService userService;
  private final AddressChangeService addressChangeService;

  @GetMapping(PROFILE_ENDPOINT)
  @Operation(summary = OP_GET_PROFILE_SUMMARY, description = OP_GET_PROFILE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<UserProfileResponse>> getUserProfile() {

    UserProfileResponse response = userService.getUserProfile();

    ApiResponseJson<UserProfileResponse> apiResponse =
        ClientHelper.buildResponse(
            MSG_PROFILE_RETRIEVED, MSG_PROFILE_RETRIEVED_DESC, response, true);

    return ResponseEntity.ok(apiResponse);
  }

  @PutMapping(NOTIFICATION_PREFERENCES_ENDPOINT)
  @Operation(
      summary = OP_UPDATE_NOTIFICATION_PREFERENCES_SUMMARY,
      description = OP_UPDATE_NOTIFICATION_PREFERENCES_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Notifications>> updateNotificationPreferences(
      @Valid @RequestBody NotificationPreferencesRequest request) {

    Notifications response = userService.updateNotificationPreferences(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_NOTIFICATION_PREFERENCES_UPDATED, "", response, true));
  }

  @GetMapping(DEVICES_ENDPOINT)
  @Operation(
      summary = OP_GET_ACTIVE_DEVICES_SUMMARY,
      description = OP_GET_ACTIVE_DEVICES_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<List<DeviceSessionResponse>>> getActiveDevices(
      HttpServletRequest httpRequest) {

    List<DeviceSessionResponse> devices = userService.getActiveDevices(httpRequest);

    return ResponseEntity.ok(ClientHelper.buildResponse(MSG_DEVICES_RETRIEVED, "", devices, true));
  }

  @GetMapping(MANAGE_DEVICES_ENDPOINT)
  @Operation(
      summary = OP_GET_MANAGE_DEVICES_SUMMARY,
      description = OP_GET_MANAGE_DEVICES_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ManageDevicesResponse>> getManageDevices(
      HttpServletRequest httpRequest) {

    ManageDevicesResponse response = userService.getManageDevices(httpRequest);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_MANAGE_DEVICES_RETRIEVED, "", response, true));
  }

  @DeleteMapping(DEVICE_ID_ENDPOINT)
  @Operation(summary = OP_LOGOUT_DEVICE_SUMMARY, description = OP_LOGOUT_DEVICE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> logoutDevice(
      @PathVariable String deviceId, @Valid @RequestBody LogoutDeviceRequest request) {

    userService.logoutDevice(deviceId, request.getPinAuthToken());

    return ResponseEntity.ok(ClientHelper.buildResponse(MSG_DEVICE_LOGGED_OUT, "", null, true));
  }

  @DeleteMapping(DEVICES_OTHERS_ENDPOINT)
  @Operation(
      summary = OP_LOGOUT_OTHER_DEVICES_SUMMARY,
      description = OP_LOGOUT_OTHER_DEVICES_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> logoutOtherDevices(
      HttpServletRequest httpRequest, @Valid @RequestBody LogoutDeviceRequest request) {

    userService.logoutOtherDevices(httpRequest, request.getPinAuthToken());

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_OTHER_SESSIONS_TERMINATED, "", null, true));
  }

  @PostMapping(CHANGE_PASSWORD_INITIATE_ENDPOINT)
  @Operation(
      summary = OP_INITIATE_CHANGE_PASSWORD_SUMMARY,
      description = OP_INITIATE_CHANGE_PASSWORD_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<InitiateChangePasswordResponse>> initiateChangePassword() {

    InitiateChangePasswordResponse response = userService.initiateChangePassword();

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_CHANGE_PWD_OTP_SENT, "", response, true));
  }

  @PostMapping(CHANGE_PASSWORD_VERIFY_OTP_ENDPOINT)
  @Operation(
      summary = OP_VERIFY_CHANGE_PASSWORD_OTP_SUMMARY,
      description = OP_VERIFY_CHANGE_PASSWORD_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<VerifyChangePasswordOtpResponse>> verifyChangePasswordOtp(
      @Valid @RequestBody VerifyChangePasswordOtpRequest request) {

    VerifyChangePasswordOtpResponse response = userService.verifyChangePasswordOtp(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_CHANGE_PWD_OTP_VERIFIED, "", response, true));
  }

  @PostMapping(CHANGE_PASSWORD_RESEND_OTP_ENDPOINT)
  @Operation(
      summary = OP_RESEND_CHANGE_PASSWORD_OTP_SUMMARY,
      description = OP_RESEND_CHANGE_PASSWORD_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> resendChangePasswordOtp(
      @Valid @RequestBody ResendChangePasswordOtpRequest request) {

    userService.resendChangePasswordOtp(request);

    return ResponseEntity.ok(ClientHelper.buildResponse(MSG_CHANGE_PWD_OTP_RESENT, "", null, true));
  }

  @PostMapping(CHANGE_PASSWORD_CONFIRM_ENDPOINT)
  @Operation(
      summary = OP_CONFIRM_CHANGE_PASSWORD_SUMMARY,
      description = OP_CONFIRM_CHANGE_PASSWORD_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> confirmChangePassword(
      @Valid @RequestBody ConfirmChangePasswordRequest request) {

    userService.confirmChangePassword(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_CHANGE_PWD_SUCCESS, MSG_CHANGE_PWD_SUCCESS_DESC, null, true));
  }

  @PostMapping(CHANGE_EMAIL_INITIATE_ENDPOINT)
  @Operation(
      summary = OP_INITIATE_CHANGE_EMAIL_SUMMARY,
      description = OP_INITIATE_CHANGE_EMAIL_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<InitiateChangeEmailResponse>> initiateChangeEmail(
      @Valid @RequestBody InitiateChangeEmailRequest request) {

    InitiateChangeEmailResponse response = userService.initiateChangeEmail(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_CHANGE_EMAIL_OTP_SENT, "", response, true));
  }

  @PostMapping(CHANGE_EMAIL_VERIFY_OTP_ENDPOINT)
  @Operation(
      summary = OP_VERIFY_CHANGE_EMAIL_OTP_SUMMARY,
      description = OP_VERIFY_CHANGE_EMAIL_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<VerifyChangeEmailOtpResponse>> verifyChangeEmailOtp(
      @Valid @RequestBody VerifyChangeEmailOtpRequest request) {

    VerifyChangeEmailOtpResponse response = userService.verifyChangeEmailOtp(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_CHANGE_EMAIL_OTP_VERIFIED, "", response, true));
  }

  @PostMapping(CHANGE_EMAIL_RESEND_OTP_ENDPOINT)
  @Operation(
      summary = OP_RESEND_CHANGE_EMAIL_OTP_SUMMARY,
      description = OP_RESEND_CHANGE_EMAIL_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> resendChangeEmailOtp(
      @Valid @RequestBody ResendChangeEmailOtpRequest request) {

    userService.resendChangeEmailOtp(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_CHANGE_EMAIL_OTP_RESENT, "", null, true));
  }

  @PostMapping(CHANGE_EMAIL_CONFIRM_ENDPOINT)
  @Operation(
      summary = OP_CONFIRM_CHANGE_EMAIL_SUMMARY,
      description = OP_CONFIRM_CHANGE_EMAIL_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> confirmChangeEmail(
      @Valid @RequestBody ConfirmChangeEmailRequest request) {

    userService.confirmChangeEmail(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_CHANGE_EMAIL_SUCCESS, MSG_CHANGE_EMAIL_SUCCESS_DESC, null, true));
  }

  @PostMapping(CHANGE_PHONE_INITIATE_ENDPOINT)
  @Operation(
      summary = OP_INITIATE_CHANGE_PHONE_SUMMARY,
      description = OP_INITIATE_CHANGE_PHONE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<InitiateChangePhoneResponse>> initiateChangePhone(
      @Valid @RequestBody InitiateChangePhoneRequest request) {

    InitiateChangePhoneResponse response = userService.initiateChangePhone(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_CHANGE_PHONE_OTP_SENT, "", response, true));
  }

  @PostMapping(CHANGE_PHONE_VERIFY_OTP_ENDPOINT)
  @Operation(
      summary = OP_VERIFY_CHANGE_PHONE_OTP_SUMMARY,
      description = OP_VERIFY_CHANGE_PHONE_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<VerifyChangePhoneOtpResponse>> verifyChangePhoneOtp(
      @Valid @RequestBody VerifyChangePhoneOtpRequest request) {

    VerifyChangePhoneOtpResponse response = userService.verifyChangePhoneOtp(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_CHANGE_PHONE_OTP_VERIFIED, "", response, true));
  }

  @PostMapping(CHANGE_PHONE_RESEND_OTP_ENDPOINT)
  @Operation(
      summary = OP_RESEND_CHANGE_PHONE_OTP_SUMMARY,
      description = OP_RESEND_CHANGE_PHONE_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> resendChangePhoneOtp(
      @Valid @RequestBody ResendChangePhoneOtpRequest request) {

    userService.resendChangePhoneOtp(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_CHANGE_PHONE_OTP_RESENT, "", null, true));
  }

  @PostMapping(CHANGE_PHONE_CONFIRM_ENDPOINT)
  @Operation(
      summary = OP_CONFIRM_CHANGE_PHONE_SUMMARY,
      description = OP_CONFIRM_CHANGE_PHONE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> confirmChangePhone(
      @Valid @RequestBody ConfirmChangePhoneRequest request) {

    userService.confirmChangePhone(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_CHANGE_PHONE_SUCCESS, MSG_CHANGE_PHONE_SUCCESS_DESC, null, true));
  }

  @PostMapping(FORGOT_PIN_INITIATE_ENDPOINT)
  @Operation(
      summary = OP_INITIATE_FORGOT_PIN_SUMMARY,
      description = OP_INITIATE_FORGOT_PIN_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ForgotPinInitiateResponse>> initiateForgotPin() {

    ForgotPinInitiateResponse response = userService.initiateForgotPin();

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_FORGOT_PIN_OTP_SENT, "", response, true));
  }

  @PostMapping(FORGOT_PIN_VERIFY_OTP_ENDPOINT)
  @Operation(
      summary = OP_VERIFY_FORGOT_PIN_OTP_SUMMARY,
      description = OP_VERIFY_FORGOT_PIN_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ForgotPinVerifyOtpResponse>> verifyForgotPinOtp(
      @Valid @RequestBody ForgotPinVerifyOtpRequest request) {

    ForgotPinVerifyOtpResponse response = userService.verifyForgotPinOtp(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_FORGOT_PIN_OTP_VERIFIED, "", response, true));
  }

  @PostMapping(FORGOT_PIN_RESEND_OTP_ENDPOINT)
  @Operation(
      summary = OP_RESEND_FORGOT_PIN_OTP_SUMMARY,
      description = OP_RESEND_FORGOT_PIN_OTP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> resendForgotPinOtp(
      @Valid @RequestBody ForgotPinResendOtpRequest request) {

    userService.resendForgotPinOtp(request);

    return ResponseEntity.ok(ClientHelper.buildResponse(MSG_FORGOT_PIN_OTP_RESENT, "", null, true));
  }

  @PostMapping(FORGOT_PIN_CONFIRM_ENDPOINT)
  @Operation(
      summary = OP_CONFIRM_FORGOT_PIN_SUMMARY,
      description = OP_CONFIRM_FORGOT_PIN_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> confirmForgotPin(
      @Valid @RequestBody ForgotPinConfirmRequest request) {

    userService.confirmForgotPin(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_FORGOT_PIN_SUCCESS, MSG_FORGOT_PIN_SUCCESS_DESC, null, true));
  }

  @PostMapping(CHANGE_PIN_VERIFY_OLD_ENDPOINT)
  @Operation(summary = OP_VERIFY_OLD_PIN_SUMMARY, description = OP_VERIFY_OLD_PIN_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<VerifyOldPinResponse>> verifyOldPin(
      @Valid @RequestBody VerifyOldPinRequest request) {

    VerifyOldPinResponse response = userService.verifyOldPin(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_CHANGE_PIN_OLD_VERIFIED, "", response, true));
  }

  @PostMapping(CHANGE_PIN_CONFIRM_ENDPOINT)
  @Operation(
      summary = OP_CONFIRM_CHANGE_PIN_SUMMARY,
      description = OP_CONFIRM_CHANGE_PIN_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> confirmChangePin(
      @Valid @RequestBody ConfirmChangePinRequest request) {

    userService.confirmChangePin(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_CHANGE_PIN_SUCCESS, MSG_CHANGE_PIN_SUCCESS_DESC, null, true));
  }

  @PostMapping(CHANGE_ADDRESS_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_CHANGE_ADDRESS)
  @Operation(summary = OP_CHANGE_ADDRESS_SUMMARY, description = OP_CHANGE_ADDRESS_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> changeAddress(
      @Valid @RequestBody ChangeAddressRequest request) {

    addressChangeService.submitAddress(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_CHANGE_ADDRESS_RECEIVED, "", null, true));
  }

  @PostMapping(
      value = CHANGE_ADDRESS_DOCUMENT_ENDPOINT,
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @RateLimiter(name = RATE_LIMITER_CHANGE_ADDRESS_DOCUMENT)
  @Operation(
      summary = OP_CHANGE_ADDRESS_DOCUMENT_SUMMARY,
      description = OP_CHANGE_ADDRESS_DOCUMENT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> changeAddressDocument(
      @Valid @ModelAttribute ChangeAddressDocumentRequest request) {

    String message = addressChangeService.submitAddressDocument(request);

    return ResponseEntity.ok(ClientHelper.buildResponse(message, "", null, true));
  }
}

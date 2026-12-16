package com.fundquest.digitalbanking.usermanagement.controller;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.usermanagement.dto.request.ApplyAddressChangeRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ApplyEmailChangeRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ApplyPhoneChangeRequest;
import com.fundquest.digitalbanking.usermanagement.service.AddressChangeService;
import com.fundquest.digitalbanking.usermanagement.service.UserService;
import com.fundquest.digitalbanking.util.ClientHelper;
import com.fundquest.digitalbanking.util.InternalAuthHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/internal/users")
@RequiredArgsConstructor
@Tag(
    name = "Internal User Contact",
    description = "Backoffice-approved phone/email changes (service-to-service)")
public class InternalUserContactController {

  private final UserService userService;
  private final AddressChangeService addressChangeService;

  private final InternalAuthHelper internalAuthHelper;

  @Operation(summary = "Apply an approved phone number change")
  @PutMapping("/{userId}/phone")
  public ResponseEntity<ApiResponseJson<Void>> applyPhoneChange(
      @PathVariable String userId,
      @Valid @RequestBody ApplyPhoneChangeRequest request,
      @RequestHeader(value = "X-Internal-Key", required = false) String internalAuthHeader) {

    if (!internalAuthHelper.isAuthorized(internalAuthHeader)) {
      log.warn("Internal phone change rejected for userId={}: invalid X-Internal-Key", userId);
      return internalAuthHelper.unauthorized();
    }
    userService.applyApprovedPhoneChange(userId, request.getNewPhoneNumber());
    return ResponseEntity.ok(
        ClientHelper.buildResponse("Phone number updated successfully", "", null, true));
  }

  @Operation(summary = "Apply an approved email change")
  @PutMapping("/{userId}/email")
  public ResponseEntity<ApiResponseJson<Void>> applyEmailChange(
      @PathVariable String userId,
      @Valid @RequestBody ApplyEmailChangeRequest request,
      @RequestHeader(value = "X-Internal-Key", required = false) String internalAuthHeader) {

    if (!internalAuthHelper.isAuthorized(internalAuthHeader)) {
      log.warn("Internal email change rejected for userId={}: invalid X-Internal-Key", userId);
      return internalAuthHelper.unauthorized();
    }
    userService.applyApprovedEmailChange(userId, request.getNewEmail());
    return ResponseEntity.ok(
        ClientHelper.buildResponse("Email updated successfully", "", null, true));
  }

  @Operation(summary = "Apply an approved address change")
  @PutMapping("/{userId}/address")
  public ResponseEntity<ApiResponseJson<Void>> applyAddressChange(
      @PathVariable String userId,
      @Valid @RequestBody ApplyAddressChangeRequest request,
      @RequestHeader(value = "X-Internal-Key", required = false) String internalAuthHeader) {

    if (!internalAuthHelper.isAuthorized(internalAuthHeader)) {
      log.warn("Internal address change rejected for userId={}: invalid X-Internal-Key", userId);
      return internalAuthHelper.unauthorized();
    }
    addressChangeService.applyApprovedAddressChange(userId, request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse("Address updated successfully", "", null, true));
  }
}

package com.fundquest.digitalbanking.usermanagement.controller;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.usermanagement.dto.request.LocationCaptureRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.LocationConsentRequest;
import com.fundquest.digitalbanking.usermanagement.dto.response.LocationCaptureResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.LocationConsentResponse;
import com.fundquest.digitalbanking.usermanagement.service.LocationService;
import com.fundquest.digitalbanking.util.ClientHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(USER_MANAGEMENT_BASE_PATH)
@Tag(name = TAG_USER_MANAGEMENT, description = TAG_USER_MANAGEMENT_DESCRIPTION)
public class LocationController {

  private final LocationService locationService;

  @PutMapping(LOCATION_CONSENT_ENDPOINT)
  @Operation(summary = OP_LOCATION_CONSENT_SUMMARY, description = OP_LOCATION_CONSENT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<LocationConsentResponse>> updateConsent(
      @Valid @RequestBody LocationConsentRequest request) {

    LocationConsentResponse response = locationService.updateConsent(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_LOCATION_CONSENT_UPDATED, MSG_LOCATION_CONSENT_UPDATED_DESC, response, true));
  }

  @PostMapping(LOCATION_CAPTURE_ENDPOINT)
  @Operation(summary = OP_LOCATION_CAPTURE_SUMMARY, description = OP_LOCATION_CAPTURE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<LocationCaptureResponse>> captureLocation(
      @Valid @RequestBody LocationCaptureRequest request) {

    LocationCaptureResponse response = locationService.captureLocation(request);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_LOCATION_CAPTURED, MSG_LOCATION_CAPTURED_DESC, response, true));
  }
}

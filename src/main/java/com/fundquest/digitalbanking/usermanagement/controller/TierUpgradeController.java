package com.fundquest.digitalbanking.usermanagement.controller;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.common.ratelimiter.RateLimiter;
import com.fundquest.digitalbanking.models.enumeration.AddressDocumentType;
import com.fundquest.digitalbanking.models.enumeration.IdentityDocumentType;
import com.fundquest.digitalbanking.usermanagement.dto.request.AddressDocumentUploadRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.AddressSubmissionRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.AddressSuggestRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.NextOfKinSubmitRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ReverseGeocodeRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.Tier3IdentityDocumentUploadRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.Tier3IdentitySubmitRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.TierUpgradeIdentityConsentRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.TierUpgradeVerificationRequest;
import com.fundquest.digitalbanking.usermanagement.dto.response.*;
import com.fundquest.digitalbanking.usermanagement.service.TierUpgradeService;
import com.fundquest.digitalbanking.util.ClientHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(USER_MANAGEMENT_BASE_PATH)
@Tag(name = TAG_TIER_UPGRADE, description = TAG_TIER_UPGRADE_DESCRIPTION)
public class TierUpgradeController {

  private final TierUpgradeService tierUpgradeService;

  @GetMapping(TIER_UPGRADE_STATUS_ENDPOINT)
  @Operation(
      summary = OP_GET_TIER_UPGRADE_STATUS_SUMMARY,
      description = OP_GET_TIER_UPGRADE_STATUS_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<TierUpgradeStatusResponse>> getTierUpgradeStatus() {
    TierUpgradeStatusResponse response = tierUpgradeService.getTierUpgradeStatus();
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_TIER_UPGRADE_STATUS_RETRIEVED,
            MSG_TIER_UPGRADE_STATUS_RETRIEVED_DESC,
            response,
            true));
  }

  @PostMapping(TIER_UPGRADE_VERIFY_IDENTITY_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_TIER_UPGRADE_VERIFY_IDENTITY)
  @Operation(
      summary = OP_TIER_UPGRADE_VERIFY_IDENTITY_SUMMARY,
      description = OP_TIER_UPGRADE_VERIFY_IDENTITY_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<TierUpgradeVerificationResponse>> verifyIdentity(
      @Valid @RequestBody TierUpgradeVerificationRequest request) {
    TierUpgradeVerificationResponse response = tierUpgradeService.verifyIdentity(request);
    return ResponseEntity.ok(ClientHelper.buildResponse(response.getMessage(), "", response, true));
  }

  @GetMapping(TIER_UPGRADE_STATES_ENDPOINT)
  @Operation(summary = OP_GET_STATES_SUMMARY, description = OP_GET_STATES_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<StatesResponse>> getStates() {
    List<String> states = tierUpgradeService.getStates();
    StatesResponse response = StatesResponse.builder().states(states).build();
    return ResponseEntity.ok(ClientHelper.buildResponse(MSG_STATES_RETRIEVED, "", response, true));
  }

  @GetMapping(TIER_UPGRADE_LGAS_ENDPOINT)
  @Operation(summary = OP_GET_LGAS_SUMMARY, description = OP_GET_LGAS_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<LgasResponse>> getLgas(@RequestParam String state) {
    LgasResponse response = tierUpgradeService.getLgas(state);
    return ResponseEntity.ok(ClientHelper.buildResponse(MSG_LGAS_RETRIEVED, "", response, true));
  }

  @PostMapping(TIER_UPGRADE_REVERSE_GEOCODE_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_REVERSE_GEOCODE)
  @Operation(summary = OP_REVERSE_GEOCODE_SUMMARY, description = OP_REVERSE_GEOCODE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ReverseGeocodeResponse>> reverseGeocode(
      @Valid @RequestBody ReverseGeocodeRequest request) {
    ReverseGeocodeResponse response = tierUpgradeService.reverseGeocode(request);
    return ResponseEntity.ok(ClientHelper.buildResponse(MSG_ADDRESS_FETCHED, "", response, true));
  }

  @PostMapping(TIER_UPGRADE_ADDRESS_SUGGEST_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_ADDRESS_SUGGEST)
  @Operation(summary = OP_ADDRESS_SUGGEST_SUMMARY, description = OP_ADDRESS_SUGGEST_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<AddressSuggestResponse>> suggestAddress(
      @Valid @RequestBody AddressSuggestRequest request) {
    AddressSuggestResponse response = tierUpgradeService.suggestAddress(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_ADDRESS_SUGGESTIONS_FETCHED, "", response, true));
  }

  @PostMapping(TIER_UPGRADE_SUBMIT_ADDRESS_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_SUBMIT_ADDRESS)
  @Operation(summary = OP_SUBMIT_ADDRESS_SUMMARY, description = OP_SUBMIT_ADDRESS_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<AddressSubmissionResponse>> submitAddress(
      @Valid @RequestBody AddressSubmissionRequest request) {
    AddressSubmissionResponse response = tierUpgradeService.submitAddress(request);
    return ResponseEntity.ok(ClientHelper.buildResponse(MSG_ADDRESS_SUBMITTED, "", response, true));
  }

  @PostMapping(
      value = TIER_UPGRADE_UPLOAD_DOCUMENT_ENDPOINT,
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @RateLimiter(name = RATE_LIMITER_UPLOAD_ADDRESS_DOCUMENT)
  @Operation(
      summary = OP_UPLOAD_ADDRESS_DOCUMENT_SUMMARY,
      description = OP_UPLOAD_ADDRESS_DOCUMENT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<AddressDocumentUploadResponse>> uploadAddressDocument(
      @Valid @ModelAttribute AddressDocumentUploadRequest request) {
    AddressDocumentUploadResponse response =
        tierUpgradeService.uploadAddressDocument(request, request.getFile());
    return ResponseEntity.ok(ClientHelper.buildResponse(response.getMessage(), "", response, true));
  }

  @PostMapping(TIER_UPGRADE_SUBMIT_DOCUMENT_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_SUBMIT_ADDRESS_DOCUMENT)
  @Operation(
      summary = OP_SUBMIT_ADDRESS_DOCUMENT_SUMMARY,
      description = OP_SUBMIT_ADDRESS_DOCUMENT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> submitAddressDocument() {
    String message = tierUpgradeService.submitAddressDocument();
    return ResponseEntity.ok(ClientHelper.buildResponse(message, "", null, true));
  }

  @GetMapping(TIER_UPGRADE_DOCUMENT_TYPES_ENDPOINT)
  @Operation(
      summary = OP_GET_ADDRESS_DOCUMENT_TYPES_SUMMARY,
      description = OP_GET_ADDRESS_DOCUMENT_TYPES_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<AddressDocumentTypesResponse>> getAddressDocumentTypes() {
    AddressDocumentTypesResponse response =
        AddressDocumentTypesResponse.builder()
            .documentTypes(List.of(AddressDocumentType.values()))
            .build();
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_ADDRESS_DOCUMENT_TYPES_RETRIEVED, "", response, true));
  }

  @GetMapping(TIER3_IDENTITY_DOCUMENT_TYPES_ENDPOINT)
  @Operation(
      summary = OP_GET_IDENTITY_DOCUMENT_TYPES_SUMMARY,
      description = OP_GET_IDENTITY_DOCUMENT_TYPES_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<IdentityDocumentTypesResponse>> getIdentityDocumentTypes() {
    IdentityDocumentTypesResponse response =
        IdentityDocumentTypesResponse.builder()
            .documentTypes(List.of(IdentityDocumentType.values()))
            .build();
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_IDENTITY_DOCUMENT_TYPES_RETRIEVED, "", response, true));
  }

  @PostMapping(
      value = TIER3_IDENTITY_UPLOAD_DOCUMENT_ENDPOINT,
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @RateLimiter(name = RATE_LIMITER_TIER3_IDENTITY_UPLOAD)
  @Operation(
      summary = OP_TIER3_UPLOAD_IDENTITY_DOCUMENT_SUMMARY,
      description = OP_TIER3_UPLOAD_IDENTITY_DOCUMENT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Tier3IdentityDocumentUploadResponse>>
      uploadTier3IdentityDocument(
          @Valid @ModelAttribute Tier3IdentityDocumentUploadRequest request) {
    Tier3IdentityDocumentUploadResponse response =
        tierUpgradeService.uploadTier3IdentityDocument(request, request.getFile());
    return ResponseEntity.ok(ClientHelper.buildResponse(response.getMessage(), "", response, true));
  }

  @PostMapping(TIER3_IDENTITY_SUBMIT_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_TIER3_IDENTITY_SUBMIT)
  @Operation(
      summary = OP_TIER3_SUBMIT_IDENTITY_SUMMARY,
      description = OP_TIER3_SUBMIT_IDENTITY_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Tier3IdentitySubmitResponse>> submitTier3Identity(
      @Valid @RequestBody Tier3IdentitySubmitRequest request) {
    Tier3IdentitySubmitResponse response = tierUpgradeService.submitTier3Identity(request);
    return ResponseEntity.ok(ClientHelper.buildResponse(response.getMessage(), "", response, true));
  }

  @PostMapping(TIER3_NEXT_OF_KIN_SUBMIT_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_TIER3_NEXT_OF_KIN_SUBMIT)
  @Operation(
      summary = OP_TIER3_SUBMIT_NEXT_OF_KIN_SUMMARY,
      description = OP_TIER3_SUBMIT_NEXT_OF_KIN_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<NextOfKinSubmitResponse>> submitNextOfKin(
      @Valid @RequestBody NextOfKinSubmitRequest request) {
    NextOfKinSubmitResponse response = tierUpgradeService.submitNextOfKin(request);
    return ResponseEntity.ok(ClientHelper.buildResponse(response.getMessage(), "", response, true));
  }

  @PostMapping(TIER_UPGRADE_IDENTITY_CONSENT_ENDPOINT)
  @RateLimiter(name = RATE_LIMITER_TIER_UPGRADE_IDENTITY_CONSENT)
  @Operation(
      summary = OP_TIER_UPGRADE_IDENTITY_CONSENT_SUMMARY,
      description = OP_TIER_UPGRADE_IDENTITY_CONSENT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> recordIdentityConsent(
      @Valid @RequestBody TierUpgradeIdentityConsentRequest request) {
    tierUpgradeService.recordIdentityConsent(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_IDENTITY_CONSENT_RECORDED, "", null, true));
  }
}

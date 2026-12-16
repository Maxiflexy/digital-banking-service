package com.fundquest.digitalbanking.usermanagement.controller;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.common.ratelimiter.RateLimiter;
import com.fundquest.digitalbanking.usermanagement.dto.request.AddBeneficiaryRequest;
import com.fundquest.digitalbanking.usermanagement.dto.response.BeneficiaryResponse;
import com.fundquest.digitalbanking.usermanagement.service.BeneficiaryService;
import com.fundquest.digitalbanking.util.ClientHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(BENEFICIARY_BASE_PATH)
@Tag(name = TAG_BENEFICIARIES, description = TAG_BENEFICIARIES_DESCRIPTION)
public class BeneficiaryController {

  private final BeneficiaryService beneficiaryService;

  @PostMapping
  @RateLimiter(name = RATE_LIMITER_ADD_BENEFICIARY)
  @Operation(summary = OP_ADD_BENEFICIARY_SUMMARY, description = OP_ADD_BENEFICIARY_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> addBeneficiary(
      @Valid @RequestBody AddBeneficiaryRequest request) {

    beneficiaryService.addBeneficiary(request);

    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            ClientHelper.buildResponse(
                MSG_BENEFICIARY_ADDED, MSG_BENEFICIARY_ADDED_DESC, null, true));
  }

  @PutMapping(BENEFICIARY_FAVOURITE_ENDPOINT)
  @Operation(summary = OP_TOGGLE_FAVOURITE_SUMMARY, description = OP_TOGGLE_FAVOURITE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> toggleFavourite(@PathVariable String id) {

    beneficiaryService.toggleFavourite(id);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_BENEFICIARY_FAVOURITE_TOGGLED, "", null, true));
  }

  @DeleteMapping(BENEFICIARY_ID_ENDPOINT)
  @Operation(
      summary = OP_DELETE_BENEFICIARY_SUMMARY,
      description = OP_DELETE_BENEFICIARY_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> deleteBeneficiary(@PathVariable String id) {

    beneficiaryService.deleteBeneficiary(id);

    return ResponseEntity.ok(ClientHelper.buildResponse(MSG_BENEFICIARY_DELETED, "", null, true));
  }

  @GetMapping
  @Operation(summary = OP_GET_BENEFICIARIES_SUMMARY, description = OP_GET_BENEFICIARIES_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Page<BeneficiaryResponse>>> getBeneficiaries(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(required = false) String search,
      @RequestParam(required = false) Boolean favourite) {

    Page<BeneficiaryResponse> response =
        beneficiaryService.getBeneficiaries(page, search, favourite);

    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_BENEFICIARIES_RETRIEVED, MSG_BENEFICIARIES_RETRIEVED_DESC, response, true));
  }
}

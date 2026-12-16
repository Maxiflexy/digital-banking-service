package com.fundquest.digitalbanking.usermanagement.controller;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.UNAUTHORIZED;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.usermanagement.dto.response.BeneficiaryResponse;
import com.fundquest.digitalbanking.usermanagement.service.BeneficiaryService;
import com.fundquest.digitalbanking.util.ClientHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/internal/users")
@RequiredArgsConstructor
@Tag(name = "Internal Beneficiaries", description = "Service-to-service beneficiary lookup")
public class InternalBeneficiaryController {

  private final BeneficiaryService beneficiaryService;

  @Value("${internal.auth.header-value:}")
  private String internalAuthHeaderValue;

  @Operation(
      summary = "Get a customer's beneficiaries",
      description = "All saved beneficiaries for the  customer")
  @GetMapping("/{userId}/beneficiaries")
  public ResponseEntity<ApiResponseJson<List<BeneficiaryResponse>>> getBeneficiaries(
      @PathVariable String userId,
      @RequestParam(required = false) String search,
      @RequestParam(required = false) Boolean favourite,
      @RequestHeader(value = "X-Internal-Key", required = false) String internalAuthHeader) {

    log.info("Internal beneficiary lookup requested for userId={}", userId);

    if (StringUtils.isBlank(internalAuthHeaderValue)
        || !StringUtils.equals(internalAuthHeaderValue, internalAuthHeader)) {
      log.warn(
          "Internal beneficiary lookup rejected for userId={}: invalid or missing X-Internal-Key"
              + " (configuredValueBlank={})",
          userId,
          StringUtils.isBlank(internalAuthHeaderValue));
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(
              ClientHelper.buildResponse(
                  "Unauthorized internal request",
                  "Provided internal header is invalid",
                  null,
                  false,
                  UNAUTHORIZED));
    }

    List<BeneficiaryResponse> response =
        beneficiaryService.getBeneficiariesForUser(userId, search, favourite);
    log.info(
        "Internal beneficiary lookup for userId={} returned {} record(s)", userId, response.size());

    return ResponseEntity.ok(
        ClientHelper.buildResponse("Beneficiaries retrieved successfully", "", response, true));
  }
}

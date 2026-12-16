package com.fundquest.digitalbanking.investment.controller;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.investment.dto.request.LiquidationOutcomeRequest;
import com.fundquest.digitalbanking.investment.dto.response.LiquidationRequestInfo;
import com.fundquest.digitalbanking.investment.service.LiquidationRequestService;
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
@RequestMapping("/api/v1/internal/investments/liquidation-requests")
@RequiredArgsConstructor
@Tag(
    name = "Internal Investment Liquidation",
    description = "Backoffice decisions on liquidation requests (service-to-service)")
public class InternalLiquidationController {

  private final LiquidationRequestService liquidationRequestService;
  private final InternalAuthHelper internalAuthHelper;

  @Operation(summary = "Report the outcome of a liquidation request")
  @PutMapping("/{requestId}/outcome")
  public ResponseEntity<ApiResponseJson<LiquidationRequestInfo>> applyOutcome(
      @PathVariable String requestId,
      @Valid @RequestBody LiquidationOutcomeRequest request,
      @RequestHeader(value = "X-Internal-Key", required = false) String internalAuthHeader) {

    if (!internalAuthHelper.isAuthorized(internalAuthHeader)) {
      log.warn("Liquidation outcome rejected for requestId={}: invalid X-Internal-Key", requestId);
      return internalAuthHelper.unauthorized();
    }
    LiquidationRequestInfo response = liquidationRequestService.applyOutcome(requestId, request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse("Liquidation outcome recorded", "", response, true));
  }
}

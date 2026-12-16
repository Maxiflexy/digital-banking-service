package com.fundquest.digitalbanking.vas.controller;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.UNAUTHORIZED;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.util.ClientHelper;
import com.fundquest.digitalbanking.vas.dto.response.VasMetricsRow;
import com.fundquest.digitalbanking.vas.repository.VasTransactionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/internal/vas/metrics")
@RequiredArgsConstructor
@Tag(name = "Internal VAS Metrics", description = "Service-to-service bill payment aggregates")
public class InternalVasMetricsController {

  private final VasTransactionRepository vasTransactionRepository;

  @Value("${internal.auth.header-value:}")
  private String internalAuthHeaderValue;

  @Operation(
      summary = "Bill payment totals by bill type and status",
      description = "Count, value and provider cost in [from, to), excluding bypass rows")
  @GetMapping
  public ResponseEntity<ApiResponseJson<List<VasMetricsRow>>> getMetrics(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
      @RequestHeader(value = "X-Internal-Key", required = false) String internalAuthHeader) {
    if (!isAuthorized(internalAuthHeader)) {
      return unauthorized();
    }
    List<VasMetricsRow> rows =
        vasTransactionRepository.aggregateMetrics(from, to).stream()
            .map(
                row ->
                    VasMetricsRow.builder()
                        .billType(row.getBillType())
                        .status(row.getStatus())
                        .count(row.getCnt())
                        .totalValue(row.getTotalValue())
                        .providerCost(row.getProviderCost())
                        .build())
            .toList();
    return ResponseEntity.ok(
        ClientHelper.buildResponse("VAS metrics retrieved successfully", "", rows, true));
  }

  @Operation(
      summary = "Bill payment totals by month and status",
      description =
          "Count, value and provider cost per UTC month in [from, to), excluding bypass rows")
  @GetMapping("/monthly")
  public ResponseEntity<ApiResponseJson<List<VasMetricsRow>>> getMonthlyMetrics(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
      @RequestHeader(value = "X-Internal-Key", required = false) String internalAuthHeader) {
    if (!isAuthorized(internalAuthHeader)) {
      return unauthorized();
    }
    List<VasMetricsRow> rows =
        vasTransactionRepository.aggregateMonthlyMetrics(from, to).stream()
            .map(
                row ->
                    VasMetricsRow.builder()
                        .month(row.getMonth())
                        .status(row.getStatus())
                        .count(row.getCnt())
                        .totalValue(row.getTotalValue())
                        .providerCost(row.getProviderCost())
                        .build())
            .toList();
    return ResponseEntity.ok(
        ClientHelper.buildResponse("VAS monthly metrics retrieved successfully", "", rows, true));
  }

  private boolean isAuthorized(String internalAuthHeader) {
    boolean authorized =
        StringUtils.isNotBlank(internalAuthHeaderValue)
            && StringUtils.equals(internalAuthHeaderValue, internalAuthHeader);
    if (!authorized) {
      log.warn(
          "Internal VAS metrics request rejected: invalid or missing X-Internal-Key"
              + " (configuredValueBlank={})",
          StringUtils.isBlank(internalAuthHeaderValue));
    }
    return authorized;
  }

  private ResponseEntity<ApiResponseJson<List<VasMetricsRow>>> unauthorized() {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(
            ClientHelper.buildResponse(
                "Unauthorized internal request",
                "Provided internal header is invalid",
                null,
                false,
                UNAUTHORIZED));
  }
}

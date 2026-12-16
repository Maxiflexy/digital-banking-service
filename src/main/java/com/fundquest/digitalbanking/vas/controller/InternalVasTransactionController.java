package com.fundquest.digitalbanking.vas.controller;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.UNAUTHORIZED;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.util.ClientHelper;
import com.fundquest.digitalbanking.vas.dto.response.VasTransactionFeedPage;
import com.fundquest.digitalbanking.vas.enumeration.VasTransactionStatus;
import com.fundquest.digitalbanking.vas.service.VasTransactionFeedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.OffsetDateTime;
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
@RequestMapping("/api/v1/internal/vas/transactions")
@RequiredArgsConstructor
@Tag(name = "Internal VAS Transactions", description = "Service-to-service bill payment listing")
public class InternalVasTransactionController {

  private final VasTransactionFeedService vasTransactionFeedService;

  @Value("${internal.auth.header-value:}")
  private String internalAuthHeaderValue;

  @Operation(
      summary = "List bill payments",
      description = "Paginated, newest first. Excludes bypass rows")
  @GetMapping
  public ResponseEntity<ApiResponseJson<VasTransactionFeedPage>> search(
      @Parameter(description = "Start of the date range (inclusive)")
          @RequestParam(required = false)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
          OffsetDateTime from,
      @Parameter(description = "End of the date range (exclusive)")
          @RequestParam(required = false)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
          OffsetDateTime to,
      @RequestParam(required = false) VasTransactionStatus status,
      @Parameter(description = "Payment reference, provider transaction id or CBA reference")
          @RequestParam(required = false)
          String reference,
      @RequestParam(required = false) String userId,
      @Parameter(description = "Page number, starting at 0") @RequestParam(defaultValue = "0")
          int page,
      @Parameter(description = "Page size, from 1 to 2000") @RequestParam(defaultValue = "20")
          int size,
      @RequestHeader(value = "X-Internal-Key", required = false) String internalAuthHeader) {
    if (!isAuthorized(internalAuthHeader)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(
              ClientHelper.buildResponse(
                  "Unauthorized internal request",
                  "Provided internal header is invalid",
                  null,
                  false,
                  UNAUTHORIZED));
    }
    VasTransactionFeedPage rows =
        vasTransactionFeedService.search(
            from,
            to,
            status,
            reference,
            userId,
            Math.max(page, 0),
            Math.min(Math.max(size, 1), 2000));
    return ResponseEntity.ok(
        ClientHelper.buildResponse("VAS transactions retrieved successfully", "", rows, true));
  }

  private boolean isAuthorized(String internalAuthHeader) {
    boolean authorized =
        StringUtils.isNotBlank(internalAuthHeaderValue)
            && StringUtils.equals(internalAuthHeaderValue, internalAuthHeader);
    if (!authorized) {
      log.warn(
          "Internal VAS transactions request rejected: invalid or missing X-Internal-Key"
              + " (configuredValueBlank={})",
          StringUtils.isBlank(internalAuthHeaderValue));
    }
    return authorized;
  }
}

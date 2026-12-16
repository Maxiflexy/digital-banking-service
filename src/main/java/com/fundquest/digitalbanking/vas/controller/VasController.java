package com.fundquest.digitalbanking.vas.controller;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.provider.vas.model.response.BillerGroupsResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.BillersResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.CustomerLookupResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.PackagesResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.TransactionEnquiryResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.VendValueResponse;
import com.fundquest.digitalbanking.util.ClientHelper;
import com.fundquest.digitalbanking.vas.dto.request.VasCustomerLookupRequest;
import com.fundquest.digitalbanking.vas.dto.request.VasPayRequest;
import com.fundquest.digitalbanking.vas.dto.response.FrequentVasItem;
import com.fundquest.digitalbanking.vas.dto.response.VasTransactionDetailResponse;
import com.fundquest.digitalbanking.vas.dto.response.VasTransactionResponse;
import com.fundquest.digitalbanking.vas.service.VasService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(VAS_BASE_PATH)
@Tag(name = TAG_VAS, description = TAG_VAS_DESCRIPTION)
public class VasController {

  private final VasService vasService;

  @GetMapping(VAS_BILLER_GROUPS_ENDPOINT)
  @Operation(summary = OP_VAS_BILLER_GROUPS_SUMMARY, description = OP_VAS_BILLER_GROUPS_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<BillerGroupsResponse>> getBillerGroups() {
    BillerGroupsResponse response = vasService.getBillerGroups();
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_VAS_BILLER_GROUPS, MSG_VAS_BILLER_GROUPS_DESC, response, true));
  }

  @GetMapping(VAS_BILLERS_ENDPOINT)
  @Operation(summary = OP_VAS_BILLERS_SUMMARY, description = OP_VAS_BILLERS_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<BillersResponse>> getBillers(
      @RequestParam String groupSlug) {
    BillersResponse response = vasService.getBillersByGroup(groupSlug);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_VAS_BILLERS, MSG_VAS_BILLERS_DESC, response, true));
  }

  @GetMapping(VAS_PACKAGES_ENDPOINT)
  @Operation(summary = OP_VAS_PACKAGES_SUMMARY, description = OP_VAS_PACKAGES_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<PackagesResponse>> getPackages(
      @RequestParam String billerSlug) {
    PackagesResponse response = vasService.getPackagesByBiller(billerSlug);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_VAS_PACKAGES, MSG_VAS_PACKAGES_DESC, response, true));
  }

  @PostMapping(VAS_CUSTOMER_LOOKUP_ENDPOINT)
  @Operation(
      summary = OP_VAS_CUSTOMER_LOOKUP_SUMMARY,
      description = OP_VAS_CUSTOMER_LOOKUP_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<CustomerLookupResponse>> lookupCustomer(
      @Valid @RequestBody VasCustomerLookupRequest request) {
    CustomerLookupResponse response = vasService.lookupCustomer(request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_VAS_CUSTOMER_LOOKUP, MSG_VAS_CUSTOMER_LOOKUP_DESC, response, true));
  }

  @PostMapping(VAS_PAY_ENDPOINT)
  @Operation(summary = OP_VAS_PAY_SUMMARY, description = OP_VAS_PAY_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<VendValueResponse>> pay(
      @RequestHeader("Idempotency-Key") String idempotencyKey,
      @Valid @RequestBody VasPayRequest request) {
    VendValueResponse response = vasService.pay(request, idempotencyKey);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_VAS_PAY, MSG_VAS_PAY_DESC, response, true));
  }

  @GetMapping(VAS_TRANSACTION_ENDPOINT)
  @Operation(summary = OP_VAS_TRANSACTION_SUMMARY, description = OP_VAS_TRANSACTION_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<TransactionEnquiryResponse>> requeryTransaction(
      @RequestParam(required = false) String paymentReference,
      @RequestParam(required = false) String transactionId) {
    TransactionEnquiryResponse response =
        vasService.requeryTransaction(paymentReference, transactionId);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_VAS_TRANSACTION, MSG_VAS_TRANSACTION_DESC, response, true));
  }

  @GetMapping(VAS_HISTORY_ENDPOINT)
  @Operation(summary = OP_VAS_HISTORY_SUMMARY, description = OP_VAS_HISTORY_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Page<VasTransactionResponse>>> getHistory(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(required = false) String billerGroupSlug) {
    Page<VasTransactionResponse> response = vasService.getHistory(page, billerGroupSlug);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_VAS_HISTORY, MSG_VAS_HISTORY_DESC, response, true));
  }

  @GetMapping(VAS_HISTORY_DETAIL_ENDPOINT)
  @Operation(
      summary = OP_VAS_HISTORY_DETAIL_SUMMARY,
      description = OP_VAS_HISTORY_DETAIL_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<VasTransactionDetailResponse>> getTransactionDetail(
      @PathVariable String id) {
    VasTransactionDetailResponse response = vasService.getTransactionDetail(id);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(
            MSG_VAS_HISTORY_DETAIL, MSG_VAS_HISTORY_DETAIL_DESC, response, true));
  }

  @GetMapping(VAS_FREQUENT_ENDPOINT)
  @Operation(summary = OP_VAS_FREQUENT_SUMMARY, description = OP_VAS_FREQUENT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<List<FrequentVasItem>>> getFrequent(
      @RequestParam String type) {
    List<FrequentVasItem> response = vasService.getFrequent(type);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_VAS_FREQUENT, MSG_VAS_FREQUENT_DESC, response, true));
  }
}

package com.fundquest.digitalbanking.investment.controller;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.investment.dto.request.ProductConfigRequest;
import com.fundquest.digitalbanking.investment.dto.response.ProductConfigResponse;
import com.fundquest.digitalbanking.investment.service.ProductConfigService;
import com.fundquest.digitalbanking.util.ClientHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(BACKOFFICE_PRODUCT_CONFIG_BASE_PATH)
@Tag(name = TAG_BACKOFFICE_PRODUCT_CONFIG, description = TAG_BACKOFFICE_PRODUCT_CONFIG_DESCRIPTION)
public class ProductConfigController {

  private final ProductConfigService productConfigService;

  @GetMapping
  @Operation(
      summary = OP_PRODUCT_CONFIG_LIST_SUMMARY,
      description = OP_PRODUCT_CONFIG_LIST_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<List<ProductConfigResponse>>> list() {
    List<ProductConfigResponse> data = productConfigService.getAll();
    return ResponseEntity.ok(ClientHelper.buildResponse(MSG_PRODUCT_CONFIG_LIST, null, data, true));
  }

  @GetMapping("/{id}")
  @Operation(
      summary = OP_PRODUCT_CONFIG_GET_SUMMARY,
      description = OP_PRODUCT_CONFIG_GET_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ProductConfigResponse>> get(@PathVariable String id) {
    ProductConfigResponse data = productConfigService.getById(id);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_PRODUCT_CONFIG_RETRIEVED, null, data, true));
  }

  @PostMapping
  @Operation(
      summary = OP_PRODUCT_CONFIG_CREATE_SUMMARY,
      description = OP_PRODUCT_CONFIG_CREATE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ProductConfigResponse>> create(
      @Valid @RequestBody ProductConfigRequest request) {
    ProductConfigResponse data = productConfigService.create(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ClientHelper.buildResponse(MSG_PRODUCT_CONFIG_CREATED, null, data, true));
  }

  @PutMapping("/{id}")
  @Operation(
      summary = OP_PRODUCT_CONFIG_UPDATE_SUMMARY,
      description = OP_PRODUCT_CONFIG_UPDATE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<ProductConfigResponse>> update(
      @PathVariable String id, @Valid @RequestBody ProductConfigRequest request) {
    ProductConfigResponse data = productConfigService.update(id, request);
    return ResponseEntity.ok(
        ClientHelper.buildResponse(MSG_PRODUCT_CONFIG_UPDATED, null, data, true));
  }
}

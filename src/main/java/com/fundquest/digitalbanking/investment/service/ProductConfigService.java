package com.fundquest.digitalbanking.investment.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.MSG_RESOURCE_NOT_FOUND;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.RESOURCE_NOT_FOUND;

import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.investment.dto.request.ProductConfigRequest;
import com.fundquest.digitalbanking.investment.dto.response.ProductConfigResponse;
import com.fundquest.digitalbanking.investment.entity.FixedDepositProductConfig;
import com.fundquest.digitalbanking.investment.repository.FixedDepositProductConfigRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductConfigService {

  private final FixedDepositProductConfigRepository repository;

  @Transactional(readOnly = true)
  public List<ProductConfigResponse> getAll() {
    return repository.findAll(Sort.by("minTenorDays", "productName")).stream()
        .map(this::toResponse)
        .collect(Collectors.toList());
  }

  @Transactional(readOnly = true)
  public ProductConfigResponse getById(String id) {
    return toResponse(load(id));
  }

  @Transactional
  public ProductConfigResponse create(ProductConfigRequest request) {
    FixedDepositProductConfig config = new FixedDepositProductConfig();
    applyRequest(config, request);
    return toResponse(repository.save(config));
  }

  @Transactional
  public ProductConfigResponse update(String id, ProductConfigRequest request) {
    FixedDepositProductConfig config = load(id);
    applyRequest(config, request);
    return toResponse(repository.save(config));
  }

  private FixedDepositProductConfig load(String id) {
    return repository
        .findById(id)
        .orElseThrow(
            () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));
  }

  private void applyRequest(FixedDepositProductConfig config, ProductConfigRequest request) {
    config.setMmDealId(request.getMmDealId());
    config.setProductName(request.getProductName());
    config.setPccode(request.getPccode());
    config.setInterestRate(request.getInterestRate());
    config.setWithholdingTaxRate(request.getWithholdingTaxRate());
    config.setMinAmount(request.getMinAmount());
    config.setMaxAmount(request.getMaxAmount());
    config.setMinTenorDays(request.getMinTenorDays());
    config.setMaxTenorDays(request.getMaxTenorDays());
    config.setIsActive(request.getIsActive());
  }

  private ProductConfigResponse toResponse(FixedDepositProductConfig config) {
    return ProductConfigResponse.builder()
        .id(config.getId())
        .mmDealId(config.getMmDealId())
        .productName(config.getProductName())
        .pccode(config.getPccode())
        .interestRate(config.getInterestRate())
        .withholdingTaxRate(config.getWithholdingTaxRate())
        .penalRate(config.getPenalRate())
        .minAmount(config.getMinAmount())
        .maxAmount(config.getMaxAmount())
        .minTenorDays(config.getMinTenorDays())
        .maxTenorDays(config.getMaxTenorDays())
        .isActive(config.getIsActive())
        .createdAt(config.getCreatedAt())
        .updatedAt(config.getUpdatedAt())
        .createdBy(config.getCreatedBy())
        .build();
  }
}

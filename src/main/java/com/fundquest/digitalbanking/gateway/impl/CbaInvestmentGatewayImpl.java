package com.fundquest.digitalbanking.gateway.impl;

import static com.fundquest.digitalbanking.common.constant.AppConstants.CBA_RESPONSE_STATUS_SUCCESS;
import static com.fundquest.digitalbanking.common.constant.AppConstants.DEAL_APPROVAL_COMMENT;
import static com.fundquest.digitalbanking.common.constant.AppConstants.DEAL_APPROVAL_STATUS_ID;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.INVESTMENT_INSUFFICIENT_FUNDS;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.gateway.CbaInvestmentGateway;
import com.fundquest.digitalbanking.gateway.dto.BillPaymentDebitRequest;
import com.fundquest.digitalbanking.gateway.dto.CreateMoneyMarketDealRequest;
import com.fundquest.digitalbanking.gateway.dto.CustomerInvestmentsResponse;
import com.fundquest.digitalbanking.gateway.dto.DailyAccrualsResponse;
import com.fundquest.digitalbanking.gateway.dto.FullLiquidationRequest;
import com.fundquest.digitalbanking.gateway.dto.FullLiquidationSimulationResponse;
import com.fundquest.digitalbanking.gateway.dto.MoneyMarketDealDetailResponse;
import com.fundquest.digitalbanking.gateway.dto.MoneyMarketDealResponse;
import com.fundquest.digitalbanking.gateway.dto.MoneyMarketTrailResponse;
import com.fundquest.digitalbanking.gateway.dto.PartialLiquidationRequest;
import com.fundquest.digitalbanking.gateway.dto.PartialWithdrawalResponse;
import com.fundquest.digitalbanking.gateway.dto.SimulateMoneyMarketDealRequest;
import com.fundquest.digitalbanking.gateway.dto.SimulateMoneyMarketDealResponse;
import com.fundquest.digitalbanking.gateway.dto.SimulateTopUpRequest;
import com.fundquest.digitalbanking.gateway.dto.SimulateTopUpResponse;
import com.fundquest.digitalbanking.gateway.dto.TopUpMoneyMarketDealRequest;
import com.middleware.cba.client.CbaMiddlewareClient;
import com.middleware.cba.client.generated.model.ApproveDealRequest;
import com.middleware.cba.client.generated.model.BillPaymentCreditTransactionRequest;
import com.middleware.cba.client.generated.model.BillPaymentTransferRequest;
import com.middleware.cba.client.generated.model.BillPaymentTransferRequest.PaymentTypeEnum;
import com.middleware.cba.client.generated.model.DebitTransactionRequest;
import com.middleware.cba.client.generated.model.MoneyMarketDealApiResponse;
import com.middleware.cba.client.generated.model.MoneyMarketDealDetailApiResponse;
import com.middleware.cba.client.generated.model.MoneyMarketDealDetailData;
import com.middleware.cba.client.generated.model.MoneyMarketTrailApiResponse;
import com.middleware.cba.client.generated.model.MoneyMarketTrailEntry;
import com.middleware.cba.client.generated.model.SimulateMoneyMarketDealApiResponse;
import com.middleware.cba.client.generated.model.TransferApiResponse;
import feign.FeignException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@Slf4j
public class CbaInvestmentGatewayImpl implements CbaInvestmentGateway {

  private final CbaMiddlewareClient cbaMiddlewareClient;
  private final ObjectMapper objectMapper;

  @Override
  public SimulateMoneyMarketDealResponse simulateDeal(SimulateMoneyMarketDealRequest request) {
    log.debug("Simulating money market deal for cpId={}", request.getCpId());
    com.middleware.cba.client.generated.model.SimulateMoneyMarketDealRequest cbaRequest =
        toSimulateRequest(request);
    SimulateMoneyMarketDealApiResponse cbaResponse =
        cbaMiddlewareClient.simulateMoneyMarketDeal(cbaRequest);
    return toSimulateResponse(cbaResponse);
  }

  @Override
  public SimulateMoneyMarketDealResponse simulateLiability(SimulateMoneyMarketDealRequest request) {
    log.debug("Simulating liability deal for cpId={}", request.getCpId());
    com.middleware.cba.client.generated.model.SimulateMoneyMarketDealRequest cbaRequest =
        toSimulateRequest(request);
    com.middleware.cba.client.generated.model.SimulateLiabilityApiResponse cbaResponse =
        cbaMiddlewareClient.simulateLiability(cbaRequest);
    return toLiabilitySimulateResponse(cbaResponse);
  }

  @Override
  public MoneyMarketDealResponse createDeal(CreateMoneyMarketDealRequest request) {
    log.debug("Creating money market deal for cpId={}", request.getCpId());
    com.middleware.cba.client.generated.model.CreateMoneyMarketDealRequest cbaRequest =
        toCbaRequest(request);
    try {
      return toDealResponse(cbaMiddlewareClient.createMoneyMarketDeal(cbaRequest));
    } catch (FeignException e) {
      throw mapDealFailure(e);
    }
  }

  @Override
  public MoneyMarketTrailResponse getDealTrail(String cpId) {
    log.debug("Fetching money market trail for cpId={}", cpId);
    MoneyMarketTrailApiResponse cbaResponse = cbaMiddlewareClient.getMoneyMarketTrail(cpId);
    return toTrailResponse(cbaResponse);
  }

  @Override
  public MoneyMarketDealResponse topUpDeal(TopUpMoneyMarketDealRequest request) {
    log.debug("Topping up money market deal dealId={}", request.getDealId());
    com.middleware.cba.client.generated.model.TopUpMoneyMarketDealRequest cbaRequest =
        toTopUpCbaRequest(request);
    try {
      return toDealResponse(cbaMiddlewareClient.topUpMoneyMarketDeal(cbaRequest));
    } catch (FeignException e) {
      throw mapDealFailure(e);
    }
  }

  /** Turns a known CBA rejection into a client error; anything else is rethrown unchanged. */
  private RuntimeException mapDealFailure(FeignException e) {
    String message = cbaMessage(e);
    if (message != null && message.toLowerCase().contains("insufficient funds")) {
      return new BadRequestException(message, INVESTMENT_INSUFFICIENT_FUNDS);
    }
    return e;
  }

  private String cbaMessage(FeignException e) {
    try {
      String message = objectMapper.readTree(e.contentUTF8()).path("message").asText(null);
      return message == null || message.isBlank() ? null : message;
    } catch (Exception parseFailure) {
      return null;
    }
  }

  @Override
  public boolean approveTopUpDeal(String dealId, String topUpRef) {
    log.debug("Approving top-up deal dealId={}", dealId);
    ApproveDealRequest request = new ApproveDealRequest();
    request.setDealId(dealId);
    request.setApprovalStatusId(DEAL_APPROVAL_STATUS_ID);
    request.setComment(DEAL_APPROVAL_COMMENT);
    request.setCoreBankingRef(topUpRef);
    MoneyMarketDealApiResponse response = cbaMiddlewareClient.approveTopUpDeal(request);
    return response != null && CBA_RESPONSE_STATUS_SUCCESS.equals(response.getStatus());
  }

  @Override
  public PartialWithdrawalResponse validatePartialWithdrawal(
      String dealId, java.math.BigDecimal withdrawalAmount) {
    log.debug("Validating partial withdrawal for dealId={} amount={}", dealId, withdrawalAmount);
    com.middleware.cba.client.generated.model.ValidatePartialWithdrawalRequest req =
        new com.middleware.cba.client.generated.model.ValidatePartialWithdrawalRequest();
    req.setDealId(dealId);
    req.setWithdrawalAmount(withdrawalAmount);
    com.middleware.cba.client.generated.model.CbaResponse cbaResponse =
        cbaMiddlewareClient.validatePartialWithdrawal(req);
    return toPartialWithdrawalResponse(cbaResponse);
  }

  private PartialWithdrawalResponse toPartialWithdrawalResponse(
      com.middleware.cba.client.generated.model.CbaResponse cbaResponse) {
    if (cbaResponse == null || cbaResponse.getData() == null) {
      return PartialWithdrawalResponse.builder().build();
    }
    com.middleware.cba.client.generated.model.PartialWithdrawalData data =
        objectMapper.convertValue(
            cbaResponse.getData(),
            com.middleware.cba.client.generated.model.PartialWithdrawalData.class);
    JsonNode rawData = objectMapper.valueToTree(cbaResponse.getData());
    java.math.BigDecimal currentPrincipal =
        rawData.hasNonNull("currentPrincipal")
            ? rawData.get("currentPrincipal").decimalValue()
            : null;
    return PartialWithdrawalResponse.builder()
        .status(cbaResponse.getStatus())
        .message(cbaResponse.getMessage())
        .eligible(Boolean.TRUE.equals(data.isEligible()))
        .currentPrincipal(currentPrincipal)
        .accruedInterestAtLiquidation(data.getAccruedInterestAtLiquidation())
        .remainingPrincipal(data.getRemainingPrincipal())
        .remainingProjectedInterest(data.getRemainingProjectedInterest())
        .fees(data.getFees())
        .withholdingTax(data.getWithholdingTax())
        .interestAtMaturity(data.getInterestAtMaturity())
        .interestRate(data.getInterestRate())
        .maturityDate(data.getMaturityDate())
        .remainingDays(data.getRemainingDays())
        .build();
  }

  @Override
  public MoneyMarketDealResponse partialLiquidateDeal(PartialLiquidationRequest request) {
    log.debug("Partial liquidation for dealId={}", request.getDealId());
    com.middleware.cba.client.generated.model.PartialLiquidationRequest cbaRequest =
        toPartialLiquidationCbaRequest(request);
    MoneyMarketDealApiResponse cbaResponse = cbaMiddlewareClient.partialLiquidateDeal(cbaRequest);
    return toDealResponse(cbaResponse);
  }

  @Override
  public boolean approvePartialLiquidation(String dealId, String ref) {
    log.debug("Approving partial liquidation dealId={}", dealId);
    ApproveDealRequest request = new ApproveDealRequest();
    request.setDealId(dealId);
    request.setApprovalStatusId(DEAL_APPROVAL_STATUS_ID);
    request.setComment(DEAL_APPROVAL_COMMENT);
    request.setCoreBankingRef(ref);
    MoneyMarketDealApiResponse response = cbaMiddlewareClient.approvePartialLiquidation(request);
    return response != null && CBA_RESPONSE_STATUS_SUCCESS.equals(response.getStatus());
  }

  @Override
  public MoneyMarketDealResponse fullLiquidateDeal(FullLiquidationRequest request) {
    log.debug("Full liquidation for dealId={}", request.getDealId());
    com.middleware.cba.client.generated.model.FullLiquidationRequest cbaRequest =
        toFullLiquidationCbaRequest(request);
    MoneyMarketDealApiResponse cbaResponse = cbaMiddlewareClient.fullLiquidateDeal(cbaRequest);
    return toDealResponse(cbaResponse);
  }

  @Override
  public boolean approveFullLiquidation(String dealId, String ref) {
    log.debug("Approving full liquidation dealId={}", dealId);
    ApproveDealRequest request = new ApproveDealRequest();
    request.setDealId(dealId);
    request.setApprovalStatusId(DEAL_APPROVAL_STATUS_ID);
    request.setComment(DEAL_APPROVAL_COMMENT);
    request.setCoreBankingRef(ref);
    MoneyMarketDealApiResponse response = cbaMiddlewareClient.approveFullLiquidation(request);
    return response != null && CBA_RESPONSE_STATUS_SUCCESS.equals(response.getStatus());
  }

  @Override
  public FullLiquidationSimulationResponse simulateFullLiquidation(String dealId) {
    log.debug("Simulating full liquidation for dealId={}", dealId);
    com.middleware.cba.client.generated.model.CbaResponse cbaResponse =
        cbaMiddlewareClient.simulateFullLiquidation(dealId);
    return toFullLiquidationSimulationResponse(cbaResponse);
  }

  private FullLiquidationSimulationResponse toFullLiquidationSimulationResponse(
      com.middleware.cba.client.generated.model.CbaResponse cbaResponse) {
    if (cbaResponse == null || cbaResponse.getData() == null) {
      return FullLiquidationSimulationResponse.builder().build();
    }
    com.middleware.cba.client.generated.model.FullLiquidationSimulationData data =
        objectMapper.convertValue(
            cbaResponse.getData(),
            com.middleware.cba.client.generated.model.FullLiquidationSimulationData.class);
    return FullLiquidationSimulationResponse.builder()
        .status(cbaResponse.getStatus())
        .message(cbaResponse.getMessage())
        .dealId(data.getDealId())
        .principal(data.getPrincipal())
        .accruedGrossInterest(data.getAccruedGrossInterest())
        .totalInterestAccrued(data.getTotalInterestAccrued())
        .penalRate(data.getPenalRate())
        .penalAmount(data.getPenalAmount())
        .whtRate(data.getWhtRate())
        .whtAmount(data.getWhtAmount())
        .netPayout(data.getNetPayout())
        .remainingDays(data.getRemainingDays())
        .maturityDate(data.getMaturityDate())
        .build();
  }

  private com.middleware.cba.client.generated.model.PartialLiquidationRequest
      toPartialLiquidationCbaRequest(PartialLiquidationRequest req) {
    com.middleware.cba.client.generated.model.PartialLiquidationRequest cbaReq =
        new com.middleware.cba.client.generated.model.PartialLiquidationRequest();
    cbaReq.setDealId(req.getDealId());
    cbaReq.setMmDealId(req.getMmDealId());
    cbaReq.setCpId(req.getCpId());
    cbaReq.setLiquidationAmount(req.getLiquidationAmount());
    cbaReq.setRemainingPrincipal(req.getRemainingPrincipal());
    cbaReq.setInterestAmount(req.getInterestAmount());
    cbaReq.setMaturityAmount(req.getMaturityAmount());
    cbaReq.setInterestArchived(req.getInterestArchived());
    cbaReq.setPenalRate(req.getPenalRate());
    cbaReq.setWhtRate(req.getWhtRate());
    cbaReq.setTenor(req.getTenor());
    cbaReq.setInterestRate(req.getInterestRate());
    cbaReq.setSettlementAccount(req.getSettlementAccount());
    cbaReq.setEffectiveDate(req.getEffectiveDate());
    cbaReq.setMaturityDate(req.getMaturityDate());
    cbaReq.setRemark(req.getRemark());
    return cbaReq;
  }

  private com.middleware.cba.client.generated.model.FullLiquidationRequest
      toFullLiquidationCbaRequest(FullLiquidationRequest req) {
    com.middleware.cba.client.generated.model.FullLiquidationRequest cbaReq =
        new com.middleware.cba.client.generated.model.FullLiquidationRequest();
    cbaReq.setDealId(req.getDealId());
    cbaReq.setMmDealId(req.getMmDealId());
    cbaReq.setCpId(req.getCpId());
    cbaReq.setInterestAmount(req.getInterestAmount());
    cbaReq.setMaturityAmount(req.getMaturityAmount());
    cbaReq.setInterestArchived(req.getInterestArchived());
    cbaReq.setPenalRate(req.getPenalRate());
    cbaReq.setPenalAmount(req.getPenalAmount());
    cbaReq.setWhtRate(req.getWhtRate());
    cbaReq.setWhtAmount(req.getWhtAmount());
    cbaReq.setTenor(req.getTenor());
    cbaReq.setInterestRate(req.getInterestRate());
    cbaReq.setSettlementAccount(req.getSettlementAccount());
    cbaReq.setEffectiveDate(req.getEffectiveDate());
    cbaReq.setMaturityDate(req.getMaturityDate());
    cbaReq.setRemark(req.getRemark());
    return cbaReq;
  }

  private com.middleware.cba.client.generated.model.TopUpMoneyMarketDealRequest toTopUpCbaRequest(
      TopUpMoneyMarketDealRequest req) {
    com.middleware.cba.client.generated.model.TopUpMoneyMarketDealRequest cbaReq =
        new com.middleware.cba.client.generated.model.TopUpMoneyMarketDealRequest();
    cbaReq.setDealId(req.getDealId());
    cbaReq.setMmDealId(req.getMmDealId());
    cbaReq.setCustomerId(req.getCustomerId());
    cbaReq.setTopUpAmount(req.getTopUpAmount());
    cbaReq.setDebitAccountNumber(req.getDebitAccountNumber());
    cbaReq.setAdditionalTenorDays(req.getAdditionalTenorDays());
    cbaReq.setInterestRate(req.getInterestRate());
    cbaReq.setEnableFrequency(req.isEnableFrequency());
    cbaReq.setFrequencyValue(req.getFrequencyValue());
    cbaReq.setFirstPaymentDate(req.getFirstPaymentDate());
    cbaReq.setDealCreatedBy(req.getDealCreatedBy());
    cbaReq.setAutoRollover(req.isAutoRollover());
    cbaReq.setAutoRolloverType(req.getAutoRolloverType());
    cbaReq.setRemark(req.getRemark());
    return cbaReq;
  }

  private com.middleware.cba.client.generated.model.SimulateMoneyMarketDealRequest
      toSimulateRequest(SimulateMoneyMarketDealRequest req) {
    com.middleware.cba.client.generated.model.SimulateMoneyMarketDealRequest cbaReq =
        new com.middleware.cba.client.generated.model.SimulateMoneyMarketDealRequest();
    cbaReq.setMmDealId(req.getMmDealId());
    cbaReq.setCpId(req.getCpId());
    cbaReq.setPrincipalAmount(req.getPrincipalAmount());
    cbaReq.setTenor(req.getTenor());
    cbaReq.setInterestRate(req.getInterestRate());
    cbaReq.setSettlementAccount(req.getSettlementAccount());
    cbaReq.setTerminateAcctNo(req.getTerminateAcctNo());
    cbaReq.setRemark(req.getRemark());
    cbaReq.setAutoRollover(req.isAutoRollover());
    return cbaReq;
  }

  private SimulateMoneyMarketDealResponse toSimulateResponse(
      SimulateMoneyMarketDealApiResponse cbaResponse) {
    SimulateMoneyMarketDealResponse response = new SimulateMoneyMarketDealResponse();
    if (cbaResponse == null || cbaResponse.getData() == null) {
      return response;
    }
    com.middleware.cba.client.generated.model.SimulateMoneyMarketDealData data =
        cbaResponse.getData();
    response.setEffectiveDate(data.getEffectiveDate());
    response.setGrossInterestAmount(data.getGrossInterestAmount());
    response.setWithholdingTaxRate(data.getWithholdingTaxRate());
    response.setWithholdingTaxAmount(data.getWithholdingTaxAmount());
    response.setNetInterestAmount(data.getNetInterestAmount());
    response.setMaturityAmount(data.getMaturityAmount());
    response.setMaturityDate(data.getMaturityDate());
    return response;
  }

  private SimulateMoneyMarketDealResponse toLiabilitySimulateResponse(
      com.middleware.cba.client.generated.model.SimulateLiabilityApiResponse cbaResponse) {
    SimulateMoneyMarketDealResponse response = new SimulateMoneyMarketDealResponse();
    if (cbaResponse == null || cbaResponse.getData() == null) {
      return response;
    }
    com.middleware.cba.client.generated.model.SimulateLiabilityData data = cbaResponse.getData();
    response.setEffectiveDate(data.getEffectiveDate());
    response.setGrossInterestAmount(data.getGrossInterestAmount());
    response.setWithholdingTaxRate(data.getWithholdingTaxRate());
    response.setWithholdingTaxAmount(data.getWithholdingTaxAmount());
    response.setNetInterestAmount(data.getNetInterestAmount());
    response.setMaturityAmount(data.getMaturityAmount());
    response.setMaturityDate(data.getMaturityDate());
    response.setDiscount(data.getDiscount());
    response.setEffectiveYield(data.getEffectiveYield());
    return response;
  }

  private com.middleware.cba.client.generated.model.CreateMoneyMarketDealRequest toCbaRequest(
      CreateMoneyMarketDealRequest req) {
    com.middleware.cba.client.generated.model.CreateMoneyMarketDealRequest cbaReq =
        new com.middleware.cba.client.generated.model.CreateMoneyMarketDealRequest();
    cbaReq.setCpId(req.getCpId());
    cbaReq.setMmDealId(req.getMmDealId());
    cbaReq.setPrincipalAmount(req.getPrincipalAmount());
    cbaReq.setEffectiveDate(req.getEffectiveDate());
    cbaReq.setTenor(req.getTenor());
    cbaReq.setInterestRate(req.getInterestRate());
    cbaReq.setSettlementAccount(req.getSettlementAccount());
    cbaReq.setTerminateAcctNo(req.getTerminateAcctNo());
    cbaReq.setRemark(req.getRemark());
    cbaReq.setDealCreatedBy(req.getDealCreatedBy());
    cbaReq.setAutoRollover(req.isAutoRollover());
    cbaReq.setAutoRolloverType(req.getAutoRolloverType());
    cbaReq.setEnableFrequency(req.isEnableFrequency());
    cbaReq.setFrequencyValue(req.getFrequencyValue());
    cbaReq.setFirstPaymentDate(req.getFirstPaymentDate());
    cbaReq.setAccountOfficerCode(req.getAccountOfficerCode());
    cbaReq.setIntroducerCode(req.getIntroducerCode());
    cbaReq.setMaturityAmount(req.getMaturityAmount());
    cbaReq.setInterestAmount(req.getInterestAmount());
    cbaReq.setTaxCharge(req.getTaxCharge());
    cbaReq.setCharge(req.getCharge());
    cbaReq.setDiscount(req.getDiscount());
    cbaReq.setDiscountValue(req.getDiscountValue());
    cbaReq.setEffectiveYield(req.getEffectiveYield());
    cbaReq.setMaturityDate(req.getMaturityDate());
    cbaReq.setAllowRate(req.isAllowRate());
    cbaReq.setAllowTenor(req.isAllowTenor());
    return cbaReq;
  }

  @Override
  public CustomerInvestmentsResponse getCustomerInvestments(String cpId, int page, int size) {
    log.debug("Fetching customer investments for cpId={} page={} size={}", cpId, page, size);
    try {
      com.middleware.cba.client.generated.model.CbaResponse cbaResponse =
          cbaMiddlewareClient.getCustomerInvestments(cpId, page, size);
      if (cbaResponse == null || cbaResponse.getData() == null) {
        return null;
      }
      CustomerInvestmentsResponse response = new CustomerInvestmentsResponse();
      response.setStatus(cbaResponse.getStatus());
      response.setMessage(cbaResponse.getMessage());
      CustomerInvestmentsResponse.Data data =
          objectMapper.convertValue(cbaResponse.getData(), CustomerInvestmentsResponse.Data.class);
      response.setData(data);
      return response;
    } catch (Exception e) {
      log.warn("CBA customer investments fetch failed for cpId={}: {}", cpId, e.getMessage());
      return null;
    }
  }

  @Override
  public DailyAccrualsResponse getDailyAccruals(String dealId, int page, int size) {
    log.debug("Fetching daily accruals for dealId={} page={} size={}", dealId, page, size);
    try {
      com.middleware.cba.client.generated.model.CbaResponse cbaResponse =
          cbaMiddlewareClient.getDailyAccruals(dealId, page, size);
      if (cbaResponse == null || cbaResponse.getData() == null) {
        return null;
      }
      DailyAccrualsResponse response = new DailyAccrualsResponse();
      response.setStatus(cbaResponse.getStatus());
      response.setMessage(cbaResponse.getMessage());
      DailyAccrualsResponse.Data data =
          objectMapper.convertValue(cbaResponse.getData(), DailyAccrualsResponse.Data.class);
      response.setData(data);
      return response;
    } catch (Exception e) {
      log.warn("CBA daily accruals fetch failed for dealId={}: {}", dealId, e.getMessage());
      return null;
    }
  }

  @Override
  public SimulateTopUpResponse simulateTopUp(SimulateTopUpRequest request) {
    log.debug(
        "Simulating top-up for dealId={} amount={}", request.getDealId(), request.getTopUpAmount());
    try {
      com.middleware.cba.client.generated.model.TopUpSimulationRequest clientRequest =
          new com.middleware.cba.client.generated.model.TopUpSimulationRequest();
      clientRequest.setDealId(request.getDealId());
      clientRequest.setTopUpAmount(request.getTopUpAmount());
      com.middleware.cba.client.generated.model.CbaResponse cbaResponse =
          cbaMiddlewareClient.simulateTopUp(clientRequest);
      if (cbaResponse == null || cbaResponse.getData() == null) {
        return null;
      }
      SimulateTopUpResponse response = new SimulateTopUpResponse();
      response.setStatus(cbaResponse.getStatus());
      response.setMessage(cbaResponse.getMessage());
      SimulateTopUpResponse.Data data =
          objectMapper.convertValue(cbaResponse.getData(), SimulateTopUpResponse.Data.class);
      response.setData(data);
      return response;
    } catch (Exception e) {
      log.warn(
          "CBA top-up simulation failed for dealId={}: {}", request.getDealId(), e.getMessage());
      return null;
    }
  }

  @Override
  public MoneyMarketDealDetailResponse getMoneyMarketDealDetail(String dealId) {
    log.debug("Fetching money market deal detail for dealId={}", dealId);
    try {
      MoneyMarketDealDetailApiResponse cbaResponse =
          cbaMiddlewareClient.getMoneyMarketDealDetail(dealId);
      return toDealDetailResponse(cbaResponse);
    } catch (Exception e) {
      log.warn("CBA deal detail unavailable for dealId={}: {}", dealId, e.getMessage());
      return null;
    }
  }

  @Override
  public boolean approveDeal(String dealId, String coreBankingRef) {
    log.debug("Approving money market deal dealId={}", dealId);
    ApproveDealRequest request = new ApproveDealRequest();
    request.setDealId(dealId);
    request.setApprovalStatusId(DEAL_APPROVAL_STATUS_ID);
    request.setComment(DEAL_APPROVAL_COMMENT);
    request.setCoreBankingRef(coreBankingRef);
    MoneyMarketDealApiResponse response = cbaMiddlewareClient.approveDeal(request);
    return response != null && CBA_RESPONSE_STATUS_SUCCESS.equals(response.getStatus());
  }

  private MoneyMarketDealDetailResponse toDealDetailResponse(
      MoneyMarketDealDetailApiResponse cbaResponse) {
    if (cbaResponse == null || cbaResponse.getData() == null) {
      return null;
    }
    MoneyMarketDealDetailData data = cbaResponse.getData();
    return MoneyMarketDealDetailResponse.builder()
        .dealId(data.getDealId())
        .productName(data.getProductName())
        .productCode(data.getProductCode())
        .customerCode(data.getCustomerCode())
        .customerName(data.getCustomerName())
        .principalAmount(data.getPrincipalAmount())
        .interestAmount(data.getInterestAmount())
        .maturityAmount(data.getMaturityAmount())
        .interestRate(data.getInterestRate())
        .tenor(data.getTenor())
        .effectiveDate(data.getEffectiveDate())
        .maturityDate(data.getMaturityDate())
        .ref(data.getRef())
        .dealApproved(data.isDealApproved())
        .mDealStatusId(data.getMdealStatusId())
        .remark(data.getRemark())
        .settlementAccount(data.getSettlementAccount())
        .build();
  }

  private MoneyMarketDealResponse toDealResponse(MoneyMarketDealApiResponse cbaResponse) {
    MoneyMarketDealResponse response = new MoneyMarketDealResponse();
    if (cbaResponse == null) {
      return response;
    }
    response.setStatus(cbaResponse.getStatus());
    response.setMessage(cbaResponse.getMessage());

    MoneyMarketDealResponse.DealData data = new MoneyMarketDealResponse.DealData();
    if (cbaResponse.getData() != null) {
      data.setDealId(cbaResponse.getData().getDealId());
      data.setInvestmentId(cbaResponse.getData().getInvestmentId());
      data.setTransactionReference(cbaResponse.getData().getTransactionReference());
      data.setCoreBankingRef(cbaResponse.getData().getCoreBankingRef());
      data.setDealStatus(cbaResponse.getData().getDealStatus());
      data.setPrincipalAmount(cbaResponse.getData().getPrincipalAmount());
      data.setInterestRate(cbaResponse.getData().getInterestRate());
      data.setTenor(cbaResponse.getData().getTenor());
      data.setEffectiveDate(cbaResponse.getData().getEffectiveDate());
      data.setMaturityDate(cbaResponse.getData().getMaturityDate());
      data.setGrossInterestAmount(cbaResponse.getData().getGrossInterestAmount());
      data.setWithholdingTaxAmount(cbaResponse.getData().getWithholdingTaxAmount());
      data.setNetInterestAmount(cbaResponse.getData().getNetInterestAmount());
      data.setMaturityAmount(cbaResponse.getData().getMaturityAmount());
    }

    if (data.getDealId() == null || data.getTransactionReference() == null) {
      log.warn(
          "CBA deal response missing fields — dealId={}, transactionReference={}, status={}, message={}",
          data.getDealId(),
          data.getTransactionReference(),
          cbaResponse.getStatus(),
          cbaResponse.getMessage());
    }

    response.setData(data);
    return response;
  }

  private MoneyMarketTrailResponse toTrailResponse(MoneyMarketTrailApiResponse cbaResponse) {
    MoneyMarketTrailResponse response = new MoneyMarketTrailResponse();
    if (cbaResponse == null) {
      return response;
    }
    response.setStatus(cbaResponse.getStatus());
    response.setMessage(cbaResponse.getMessage());
    if (cbaResponse.getData() != null) {
      List<MoneyMarketTrailResponse.TrailEntry> entries =
          cbaResponse.getData().stream().map(this::toTrailEntry).collect(Collectors.toList());
      response.setData(entries);
    }
    return response;
  }

  private MoneyMarketTrailResponse.TrailEntry toTrailEntry(MoneyMarketTrailEntry cbaEntry) {
    MoneyMarketTrailResponse.TrailEntry entry = new MoneyMarketTrailResponse.TrailEntry();
    entry.setDealId(cbaEntry.getDealId());
    entry.setCpId(cbaEntry.getCpId());
    entry.setAmount(cbaEntry.getAmount());
    entry.setTenureDays(cbaEntry.getTenureDays());
    entry.setDealStatus(cbaEntry.getDealStatus());
    entry.setApproveDeal(cbaEntry.isApproveDeal());
    entry.setDisapproveDeal(cbaEntry.isDisapproveDeal());
    entry.setStartDate(cbaEntry.getStartDate());
    entry.setMaturityDate(cbaEntry.getMaturityDate());
    return entry;
  }

  @Override
  public String debitForBillPayment(BillPaymentDebitRequest request) {
    String today = LocalDate.now().toString();
    PaymentTypeEnum paymentType =
        resolvePaymentType(request.getBillerGroupSlug(), request.getPackageSlug());

    DebitTransactionRequest debit =
        new DebitTransactionRequest()
            .drAccount(request.getAccountNumber())
            .tranAmount(request.getAmount())
            .narration(request.getNarration())
            .webRequestDate(today);

    BillPaymentCreditTransactionRequest credit =
        new BillPaymentCreditTransactionRequest()
            .tranAmount(request.getAmount())
            .narration(request.getNarration())
            .webRequestDate(today);

    BillPaymentTransferRequest transferRequest =
        new BillPaymentTransferRequest()
            .paymentType(paymentType)
            .referenceNumber(request.getPaymentReference())
            .valueDate(today)
            .debitTransaction(debit)
            .creditTransaction(credit);

    log.info(
        "CBA bill payment debit: accountNumber={} amount={} ref={} paymentType={}",
        request.getAccountNumber(),
        request.getAmount(),
        request.getPaymentReference(),
        paymentType);

    TransferApiResponse response =
        cbaMiddlewareClient.createBillPaymentTransfer(
            request.getPaymentReference(), transferRequest);

    String cbaReference =
        response != null
                && response.getData() != null
                && response.getData().getReferenceNumbers() != null
                && !response.getData().getReferenceNumbers().isEmpty()
            ? response.getData().getReferenceNumbers().getFirst()
            : null;

    log.info(
        "CBA bill payment debit successful: ref={} cbaReference={}",
        request.getPaymentReference(),
        cbaReference);

    return cbaReference;
  }

  private PaymentTypeEnum resolvePaymentType(String billerGroupSlug, String packageSlug) {
    if (billerGroupSlug == null) return PaymentTypeEnum.OTHER_BILLS_PAYMENT;
    return switch (billerGroupSlug) {
      case "AIRTIME_AND_DATA" -> {
        if (packageSlug != null && packageSlug.toUpperCase().contains("DATA"))
          yield PaymentTypeEnum.DATA;
        yield PaymentTypeEnum.AIRTIME;
      }
      case "ELECTRIC_DISCO" -> PaymentTypeEnum.ELECTRICITY;
      case "PAY_TV" -> PaymentTypeEnum.CABLE_TV;
      case "BETTING_AND_LOTTERY" -> PaymentTypeEnum.BETTING_BILLS;
      default -> PaymentTypeEnum.OTHER_BILLS_PAYMENT;
    };
  }
}

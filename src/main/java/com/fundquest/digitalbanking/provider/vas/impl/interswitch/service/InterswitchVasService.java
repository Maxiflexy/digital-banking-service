package com.fundquest.digitalbanking.provider.vas.impl.interswitch.service;

import com.fundquest.digitalbanking.common.constant.ErrorConstants;
import com.fundquest.digitalbanking.exception.DigitalBankingException;
import com.fundquest.digitalbanking.provider.vas.VasEngine;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWCategoriesResponse;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWPaymentItemsResponse;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWPaymentResponse;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWServicesResponse;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWTokenResponse;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWTransactionStatusResponse;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWValidationResponse;
import com.fundquest.digitalbanking.provider.vas.model.VasProvider;
import com.fundquest.digitalbanking.provider.vas.model.request.BillersRequest;
import com.fundquest.digitalbanking.provider.vas.model.request.CustomerLookupRequest;
import com.fundquest.digitalbanking.provider.vas.model.request.PackagesRequest;
import com.fundquest.digitalbanking.provider.vas.model.request.TransactionEnquiryRequest;
import com.fundquest.digitalbanking.provider.vas.model.request.VendValueRequest;
import com.fundquest.digitalbanking.provider.vas.model.response.BillerGroupsResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.BillersResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.CustomerLookupResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.PackagesResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.TransactionEnquiryResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.VendValueResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
@Slf4j
public class InterswitchVasService implements VasEngine {

  private final RestClient passportClient;
  private final RestClient apiClient;
  private final InterswitchVasMapper mapper;

  private volatile String accessToken;
  private volatile String terminalId;
  private volatile long tokenExpiryMillis = 0;

  public InterswitchVasService(
      InterswitchVasMapper mapper,
      @Value(
              "${app.vas.interswitch.base-url:https://qa.interswitchng.com/quicktellerservice/api/v5}")
          String baseUrl,
      @Value("${app.vas.interswitch.passport-url:https://qa.interswitchng.com/passport}")
          String passportUrl,
      @Value("${app.vas.interswitch.client-id:}") String clientId,
      @Value("${app.vas.interswitch.client-secret:}") String clientSecret,
      @Value("${app.vas.interswitch.terminal-id:3PBL0001}") String defaultTerminalId) {

    this.mapper = mapper;
    this.terminalId = defaultTerminalId;
    String credentials =
        Base64.getEncoder()
            .encodeToString((clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));

    // JdkClientHttpRequestFactory gives each client its own java.net.http.HttpClient with
    // an isolated connection pool. This prevents Reactor Netty (brought in by spring-webflux)
    // from reusing the passport TLS connection for QuickTeller calls — the two paths sit on
    // different Interswitch backends and a pooled connection causes a reset on the first request
    // after every token refresh.
    this.passportClient =
        RestClient.builder()
            .baseUrl(passportUrl)
            .requestFactory(new JdkClientHttpRequestFactory())
            .defaultHeader("Authorization", "Basic " + credentials)
            .build();

    this.apiClient =
        RestClient.builder()
            .baseUrl(baseUrl)
            .requestFactory(new JdkClientHttpRequestFactory())
            .defaultHeader("Content-Type", "application/json")
            .defaultHeader("Accept", "application/json")
            .build();

    log.info(
        "Interswitch VAS config — baseUrl={} passportUrl={} clientId={}",
        baseUrl,
        passportUrl,
        clientId);
  }

  // ── Token management ──────────────────────────────────────────────────────

  private synchronized String ensureToken() {
    if (accessToken != null && System.currentTimeMillis() < tokenExpiryMillis) {
      return accessToken;
    }
    log.info("Interswitch: refreshing OAuth token");
    MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
    form.add("grant_type", "client_credentials");
    form.add("scope", "profile");

    ISWTokenResponse resp;
    try {
      resp =
          passportClient
              .post()
              .uri(InterswitchConstant.TOKEN_PATH)
              .contentType(MediaType.APPLICATION_FORM_URLENCODED)
              .body(form)
              .retrieve()
              .body(ISWTokenResponse.class);
    } catch (RestClientResponseException e) {
      log.error(
          "Interswitch token refresh failed: status={} body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException(
          "Failed to authenticate with Interswitch", ErrorConstants.VAS_PROVIDER_ERROR);
    } catch (ResourceAccessException e) {
      log.error("Interswitch token refresh connection error: {}", e.getMessage());
      throw new DigitalBankingException(
          "Connection to Interswitch failed", ErrorConstants.VAS_PROVIDER_ERROR);
    }

    if (resp == null || resp.getAccessToken() == null) {
      throw new DigitalBankingException(
          "Interswitch returned empty token", ErrorConstants.VAS_PROVIDER_ERROR);
    }

    this.accessToken = resp.getAccessToken();
    this.tokenExpiryMillis =
        System.currentTimeMillis()
            + Math.max(0, resp.getExpiresIn() * 1000 - InterswitchConstant.TOKEN_REFRESH_BUFFER_MS);
    if (resp.getTerminalId() != null && !resp.getTerminalId().isBlank()) {
      this.terminalId = resp.getTerminalId();
    }
    log.info(
        "Interswitch token refreshed — terminalId={} expiresIn={}s",
        this.terminalId,
        resp.getExpiresIn());
    return this.accessToken;
  }

  // ── VasEngine implementation ──────────────────────────────────────────────

  @Override
  public BillerGroupsResponse getBillerGroups() {
    log.info("Interswitch: fetching categories");
    ISWCategoriesResponse response;
    try {
      response =
          apiClient
              .get()
              .uri(InterswitchConstant.CATEGORIES_PATH)
              .header("Authorization", "Bearer " + ensureToken())
              .header("TerminalID", terminalId)
              .retrieve()
              .body(ISWCategoriesResponse.class);
    } catch (RestClientResponseException e) {
      log.error(
          "Interswitch getBillerGroups error: status={} body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException(
          "Failed to fetch categories from Interswitch", ErrorConstants.VAS_PROVIDER_ERROR);
    } catch (ResourceAccessException e) {
      log.error("Interswitch getBillerGroups connection error: {}", e.getMessage());
      throw new DigitalBankingException(
          "Connection to Interswitch failed", ErrorConstants.VAS_PROVIDER_ERROR);
    }
    assertSuccess(response == null ? null : response.getResponseCode(), "getBillerGroups");
    return mapper.toBillerGroups(response);
  }

  @Override
  public BillersResponse getBillersByGroup(BillersRequest request) {
    Long categoryId =
        request.getBillerGroupId() != null
            ? request.getBillerGroupId()
            : mapper.resolveGroupId(request.getBillerGroupSlug());
    log.info("Interswitch: fetching billers for categoryId={}", categoryId);

    ISWServicesResponse response;
    try {
      response =
          apiClient
              .get()
              .uri(
                  uriBuilder -> {
                    uriBuilder.path(InterswitchConstant.SERVICES_PATH);
                    if (categoryId != null) uriBuilder.queryParam("categoryId", categoryId);
                    return uriBuilder.build();
                  })
              .header("Authorization", "Bearer " + ensureToken())
              .header("TerminalID", terminalId)
              .retrieve()
              .body(ISWServicesResponse.class);
    } catch (RestClientResponseException e) {
      log.error(
          "Interswitch getBillersByGroup error: status={} body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException(
          "Failed to fetch billers from Interswitch", ErrorConstants.VAS_PROVIDER_ERROR);
    } catch (ResourceAccessException e) {
      log.error("Interswitch getBillersByGroup connection error: {}", e.getMessage());
      throw new DigitalBankingException(
          "Connection to Interswitch failed", ErrorConstants.VAS_PROVIDER_ERROR);
    }
    assertSuccess(response == null ? null : response.getResponseCode(), "getBillersByGroup");
    return mapper.toBillers(response);
  }

  @Override
  public PackagesResponse getPackagesByBiller(PackagesRequest request) {
    Long billerId =
        request.getBillerId() != null
            ? request.getBillerId()
            : mapper.resolveBillerId(request.getBillerSlug());
    log.info("Interswitch: fetching payment items for billerId={}", billerId);

    ISWPaymentItemsResponse response;
    try {
      response =
          apiClient
              .get()
              .uri(
                  uriBuilder ->
                      uriBuilder
                          .path(InterswitchConstant.PAYMENT_ITEMS_PATH)
                          .queryParam("serviceid", billerId)
                          .build())
              .header("Authorization", "Bearer " + ensureToken())
              .header("TerminalID", terminalId)
              .retrieve()
              .body(ISWPaymentItemsResponse.class);
    } catch (RestClientResponseException e) {
      log.error(
          "Interswitch getPackagesByBiller error: status={} body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException(
          "Failed to fetch payment items from Interswitch", ErrorConstants.VAS_PROVIDER_ERROR);
    } catch (ResourceAccessException e) {
      log.error("Interswitch getPackagesByBiller connection error: {}", e.getMessage());
      throw new DigitalBankingException(
          "Connection to Interswitch failed", ErrorConstants.VAS_PROVIDER_ERROR);
    }
    assertSuccess(response == null ? null : response.getResponseCode(), "getPackagesByBiller");
    return mapper.toPackages(response);
  }

  @Override
  public CustomerLookupResponse lookupCustomer(CustomerLookupRequest request) {
    log.info(
        "Interswitch: validate customer customerId={} paymentCode={}",
        request.getCustomerId(),
        request.getProductName());

    ISWValidationResponse response;
    try {
      response =
          apiClient
              .post()
              .uri(InterswitchConstant.VALIDATE_CUSTOMERS_PATH)
              .header("Authorization", "Bearer " + ensureToken())
              .header("TerminalID", terminalId)
              .body(mapper.toValidateRequest(request, terminalId))
              .retrieve()
              .body(ISWValidationResponse.class);
    } catch (RestClientResponseException e) {
      log.error(
          "Interswitch lookupCustomer error: status={} body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException(
          "Customer validation failed", ErrorConstants.VAS_CUSTOMER_NOT_FOUND);
    } catch (ResourceAccessException e) {
      log.error("Interswitch lookupCustomer connection error: {}", e.getMessage());
      throw new DigitalBankingException(
          "Connection to Interswitch failed", ErrorConstants.VAS_PROVIDER_ERROR);
    }
    assertSuccess(response == null ? null : response.getResponseCode(), "lookupCustomer");

    if (!mapper.isCustomerValid(response)) {
      log.warn(
          "Interswitch: customer validation failed customerId={} responseCode={}",
          request.getCustomerId(),
          mapper.customerResponseCode(response));
      throw new DigitalBankingException(
          "Customer not found or invalid", ErrorConstants.VAS_CUSTOMER_NOT_FOUND);
    }
    return mapper.fromValidationResponse(response, request.getProductName());
  }

  @Override
  public VendValueResponse vendValue(VendValueRequest request) {
    log.info(
        "Interswitch: payment paymentCode={} customerId={} amount={} ref={}",
        request.getPackageSlug(),
        request.getCustomerId(),
        request.getAmount(),
        request.getPaymentReference());

    ISWPaymentResponse response;
    try {
      response =
          apiClient
              .post()
              .uri(InterswitchConstant.TRANSACTIONS_PATH)
              .header("Authorization", "Bearer " + ensureToken())
              .header("TerminalID", terminalId)
              .body(mapper.toPaymentRequest(request, terminalId))
              .retrieve()
              .body(ISWPaymentResponse.class);
    } catch (RestClientResponseException e) {
      log.error(
          "Interswitch vendValue error: status={} body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException("VAS payment failed", ErrorConstants.VAS_VEND_FAILED);
    } catch (ResourceAccessException e) {
      log.error("Interswitch vendValue connection error: {}", e.getMessage());
      throw new DigitalBankingException(
          "Connection to Interswitch failed", ErrorConstants.VAS_PROVIDER_ERROR);
    }
    assertSuccess(response == null ? null : response.getResponseCode(), "vendValue");
    return mapper.fromPaymentResponse(response, request);
  }

  @Override
  public TransactionEnquiryResponse requeryTransaction(TransactionEnquiryRequest request) {
    String ref =
        request.getPaymentReference() != null
            ? InterswitchVasMapper.toIswRef(request.getPaymentReference())
            : request.getTransactionId();
    log.info("Interswitch: requery transaction ref={}", ref);

    ISWTransactionStatusResponse response;
    try {
      response =
          apiClient
              .get()
              .uri(
                  uriBuilder ->
                      uriBuilder
                          .path(InterswitchConstant.TRANSACTIONS_PATH)
                          .queryParam("requestRef", ref)
                          .build())
              .header("Authorization", "Bearer " + ensureToken())
              .header("TerminalID", terminalId)
              .retrieve()
              .body(ISWTransactionStatusResponse.class);
    } catch (RestClientResponseException e) {
      log.error(
          "Interswitch requeryTransaction error: status={} body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException(
          "Transaction requery failed", ErrorConstants.VAS_TRANSACTION_NOT_FOUND);
    } catch (ResourceAccessException e) {
      log.error("Interswitch requeryTransaction connection error: {}", e.getMessage());
      throw new DigitalBankingException(
          "Connection to Interswitch failed", ErrorConstants.VAS_PROVIDER_ERROR);
    }

    if (response == null) {
      throw new DigitalBankingException(
          "Transaction not found", ErrorConstants.VAS_TRANSACTION_NOT_FOUND);
    }
    return mapper.fromStatusResponse(response);
  }

  @Override
  public VasProvider getProvider() {
    return VasProvider.INTERSWITCH;
  }

  // ── Private helpers ───────────────────────────────────────────────────────

  private void assertSuccess(String responseCode, String operation) {
    if (responseCode == null) {
      log.error("Interswitch {}: null response", operation);
      throw new DigitalBankingException(
          "No response from Interswitch VAS", ErrorConstants.VAS_PROVIDER_ERROR);
    }
    if (!InterswitchConstant.RC_SUCCESS.equals(responseCode)) {
      log.error("Interswitch {}: responseCode={}", operation, responseCode);
      throw new DigitalBankingException(
          "Interswitch VAS request failed (code: " + responseCode + ")",
          ErrorConstants.VAS_PROVIDER_ERROR);
    }
  }
}

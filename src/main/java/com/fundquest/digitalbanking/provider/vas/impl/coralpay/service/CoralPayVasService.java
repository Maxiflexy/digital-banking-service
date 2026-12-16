package com.fundquest.digitalbanking.provider.vas.impl.coralpay.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fundquest.digitalbanking.common.constant.ErrorConstants;
import com.fundquest.digitalbanking.exception.DigitalBankingException;
import com.fundquest.digitalbanking.provider.vas.VasEngine;
import com.fundquest.digitalbanking.provider.vas.impl.coralpay.request.CoralPayCustomerLookupRequest;
import com.fundquest.digitalbanking.provider.vas.impl.coralpay.request.CoralPayVendValueRequest;
import com.fundquest.digitalbanking.provider.vas.impl.coralpay.response.CoralPayBaseResponse;
import com.fundquest.digitalbanking.provider.vas.impl.coralpay.response.CoralPayBillerGroupItem;
import com.fundquest.digitalbanking.provider.vas.impl.coralpay.response.CoralPayBillerItem;
import com.fundquest.digitalbanking.provider.vas.impl.coralpay.response.CoralPayCustomerData;
import com.fundquest.digitalbanking.provider.vas.impl.coralpay.response.CoralPayPackageItem;
import com.fundquest.digitalbanking.provider.vas.impl.coralpay.response.CoralPayStdToken;
import com.fundquest.digitalbanking.provider.vas.impl.coralpay.response.CoralPayTokenData;
import com.fundquest.digitalbanking.provider.vas.impl.coralpay.response.CoralPayTransactionData;
import com.fundquest.digitalbanking.provider.vas.impl.coralpay.response.CoralPayVendData;
import com.fundquest.digitalbanking.provider.vas.model.VasProvider;
import com.fundquest.digitalbanking.provider.vas.model.request.BillersRequest;
import com.fundquest.digitalbanking.provider.vas.model.request.CustomerLookupRequest;
import com.fundquest.digitalbanking.provider.vas.model.request.PackagesRequest;
import com.fundquest.digitalbanking.provider.vas.model.request.TransactionEnquiryRequest;
import com.fundquest.digitalbanking.provider.vas.model.request.VendValueRequest;
import com.fundquest.digitalbanking.provider.vas.model.response.BillerGroupItem;
import com.fundquest.digitalbanking.provider.vas.model.response.BillerGroupsResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.BillerItem;
import com.fundquest.digitalbanking.provider.vas.model.response.BillersResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.CustomerLookupResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.PackageItem;
import com.fundquest.digitalbanking.provider.vas.model.response.PackagesResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.TransactionEnquiryResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.VendValueResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@Slf4j
public class CoralPayVasService implements VasEngine {

  private final WebClient webClient;
  private final ObjectMapper objectMapper;

  public CoralPayVasService(
      ObjectMapper objectMapper,
      @Value("${app.vas.coralpay.base-url:https://sandbox1.coralpay.com/coralpay-vas}")
          String baseUrl,
      @Value("${app.vas.coralpay.username:Fundquest}") String username,
      @Value("${app.vas.coralpay.password:Fundquest20$}") String password) {
    this.objectMapper = objectMapper;
    log.info(
        "CoralPay VAS config — baseUrl={} username={} passwordLength={}",
        baseUrl,
        username,
        password != null ? password.length() : 0);
    String credentials =
        Base64.getEncoder()
            .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
    // Build a standalone WebClient — not from the shared WebClient.Builder bean which injects
    // Content-Type: application/json globally. CoralPay's GET endpoints reject that header (415).
    // POST requests are fine: bodyValue() sets Content-Type: application/json via Jackson encoder.
    this.webClient =
        WebClient.builder()
            .baseUrl(baseUrl)
            .defaultHeader("Authorization", "Basic " + credentials)
            .build();
  }

  @Override
  public BillerGroupsResponse getBillerGroups() {
    log.info("CoralPay: fetching biller groups");
    CoralPayBaseResponse<List<CoralPayBillerGroupItem>> response;
    try {
      response =
          webClient
              .get()
              .uri(CoralPayConstant.BILLER_GROUPS_PATH)
              .retrieve()
              .bodyToMono(
                  new ParameterizedTypeReference<
                      CoralPayBaseResponse<List<CoralPayBillerGroupItem>>>() {})
              .block();
    } catch (WebClientResponseException e) {
      log.error(
          "CoralPay getBillerGroups HTTP error: status={}, body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException(
          "Failed to fetch biller groups from CoralPay", ErrorConstants.VAS_PROVIDER_ERROR);
    }
    assertSuccess(response, "getBillerGroups");

    List<BillerGroupItem> groups =
        toList(
            response.getResponseData(),
            item ->
                BillerGroupItem.builder()
                    .id(item.getId())
                    .name(item.getName())
                    .slug(item.getSlug())
                    .build());

    return BillerGroupsResponse.builder().groups(groups).build();
  }

  @Override
  public BillersResponse getBillersByGroup(BillersRequest request) {
    log.info(
        "CoralPay: fetching billers for group id={} slug={}",
        request.getBillerGroupId(),
        request.getBillerGroupSlug());
    CoralPayBaseResponse<List<CoralPayBillerItem>> response;
    try {
      if (request.getBillerGroupId() != null) {
        response =
            webClient
                .get()
                .uri(
                    CoralPayConstant.BILLERS_BY_GROUP_ID_PATH,
                    Map.of("groupId", request.getBillerGroupId()))
                .retrieve()
                .bodyToMono(
                    new ParameterizedTypeReference<
                        CoralPayBaseResponse<List<CoralPayBillerItem>>>() {})
                .block();
      } else {
        response =
            webClient
                .get()
                .uri(
                    CoralPayConstant.BILLERS_BY_GROUP_SLUG_PATH,
                    Map.of("groupSlug", request.getBillerGroupSlug()))
                .retrieve()
                .bodyToMono(
                    new ParameterizedTypeReference<
                        CoralPayBaseResponse<List<CoralPayBillerItem>>>() {})
                .block();
      }
    } catch (WebClientResponseException e) {
      log.error(
          "CoralPay getBillersByGroup HTTP error: status={}, body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException(
          "Failed to fetch billers from CoralPay", ErrorConstants.VAS_PROVIDER_ERROR);
    }
    assertSuccess(response, "getBillersByGroup");

    List<BillerItem> billers =
        toList(
            response.getResponseData(),
            item ->
                BillerItem.builder()
                    .id(item.getId())
                    .name(item.getName())
                    .slug(item.getSlug())
                    .groupId(item.getGroupId())
                    .skipValidation(item.isSkipValidation())
                    .build());

    return BillersResponse.builder().billers(billers).build();
  }

  @Override
  public PackagesResponse getPackagesByBiller(PackagesRequest request) {
    log.info(
        "CoralPay: fetching packages for biller id={} slug={}",
        request.getBillerId(),
        request.getBillerSlug());
    CoralPayBaseResponse<List<CoralPayPackageItem>> response;
    try {
      if (request.getBillerId() != null) {
        response =
            webClient
                .get()
                .uri(
                    CoralPayConstant.PACKAGES_BY_BILLER_ID_PATH,
                    Map.of("billerId", request.getBillerId()))
                .retrieve()
                .bodyToMono(
                    new ParameterizedTypeReference<
                        CoralPayBaseResponse<List<CoralPayPackageItem>>>() {})
                .block();
      } else {
        response =
            webClient
                .get()
                .uri(
                    CoralPayConstant.PACKAGES_BY_BILLER_SLUG_PATH,
                    Map.of("billerSlug", request.getBillerSlug()))
                .retrieve()
                .bodyToMono(
                    new ParameterizedTypeReference<
                        CoralPayBaseResponse<List<CoralPayPackageItem>>>() {})
                .block();
      }
    } catch (WebClientResponseException e) {
      log.error(
          "CoralPay getPackagesByBiller HTTP error: status={}, body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException(
          "Failed to fetch packages from CoralPay", ErrorConstants.VAS_PROVIDER_ERROR);
    }
    assertSuccess(response, "getPackagesByBiller");

    List<PackageItem> packages =
        toList(
            response.getResponseData(),
            item ->
                PackageItem.builder()
                    .id(item.getId())
                    .name(item.getName())
                    .slug(item.getSlug())
                    .amount(item.getAmount())
                    .billerId(item.getBillerId())
                    .build());

    return PackagesResponse.builder().packages(packages).build();
  }

  @Override
  public CustomerLookupResponse lookupCustomer(CustomerLookupRequest request) {
    log.info(
        "CoralPay: customer lookup customerId={} billerSlug={}",
        request.getCustomerId(),
        request.getBillerSlug());
    CoralPayCustomerLookupRequest wireRequest =
        CoralPayCustomerLookupRequest.builder()
            .customerId(request.getCustomerId())
            .orderId(request.getOrderId())
            .billerId(request.getBillerId())
            .billerSlug(request.getBillerSlug())
            .productName(request.getProductName())
            .build();

    CoralPayBaseResponse<CoralPayCustomerData> response;
    try {
      response =
          webClient
              .post()
              .uri(CoralPayConstant.CUSTOMER_LOOKUP_PATH)
              .bodyValue(wireRequest)
              .retrieve()
              .bodyToMono(
                  new ParameterizedTypeReference<CoralPayBaseResponse<CoralPayCustomerData>>() {})
              .block();
    } catch (WebClientResponseException e) {
      log.error(
          "CoralPay lookupCustomer HTTP error: status={}, body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException(
          "Customer lookup failed", ErrorConstants.VAS_CUSTOMER_NOT_FOUND);
    }
    assertSuccess(response, "lookupCustomer");

    CoralPayCustomerData data = response.getResponseData();
    CoralPayCustomerData.Customer c = data.getCustomer();

    CustomerLookupResponse.CustomerInfo customerInfo = null;
    if (c != null) {
      customerInfo =
          CustomerLookupResponse.CustomerInfo.builder()
              .firstName(c.getFirstName())
              .lastName(c.getLastName())
              .customerName(c.getCustomerName())
              .accountNumber(c.getAccountNumber())
              .customerType(c.getCustomerType())
              .arrearsBalance(c.getArrearsBalance())
              .address(c.getAddress())
              .phoneNumber(c.getPhoneNumber())
              .emailAddress(c.getEmailAddress())
              .build();
    }

    return CustomerLookupResponse.builder()
        .billerName(data.getBillerName())
        .customer(customerInfo)
        .paid(data.isPaid())
        .orderId(data.getOrderId())
        .statusCode(data.getStatusCode())
        .minPayableAmount(data.getMinPayableAmount())
        .customerMessage(data.getCustomerMessage())
        .build();
  }

  @Override
  public VendValueResponse vendValue(VendValueRequest request) {
    log.info(
        "CoralPay: vend value paymentReference={} packageSlug={} amount={}",
        request.getPaymentReference(),
        request.getPackageSlug(),
        request.getAmount());

    CoralPayVendValueRequest wireRequest =
        CoralPayVendValueRequest.builder()
            .paymentReference(request.getPaymentReference())
            .customerId(request.getCustomerId())
            .orderId(request.getOrderId())
            .packageId(request.getPackageId())
            .packageSlug(request.getPackageSlug())
            .channel(
                request.getChannel() != null
                    ? request.getChannel()
                    : CoralPayConstant.DEFAULT_CHANNEL)
            .amount(request.getAmount())
            .customerName(request.getCustomerName())
            .phoneNumber(request.getPhoneNumber())
            .email(request.getEmail())
            .accountNumber(request.getAccountNumber())
            .build();

    CoralPayBaseResponse<CoralPayVendData> response;
    try {
      response =
          webClient
              .post()
              .uri(CoralPayConstant.PROCESS_PAYMENT_PATH)
              .bodyValue(wireRequest)
              .retrieve()
              .bodyToMono(
                  new ParameterizedTypeReference<CoralPayBaseResponse<CoralPayVendData>>() {})
              .block();
    } catch (WebClientResponseException e) {
      log.error(
          "CoralPay vendValue HTTP error: status={}, body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException("VAS vend request failed", ErrorConstants.VAS_VEND_FAILED);
    }
    assertSuccess(response, "vendValue");

    return mapVendData(response.getResponseData());
  }

  @Override
  public TransactionEnquiryResponse requeryTransaction(TransactionEnquiryRequest request) {
    log.info(
        "CoralPay: requery transaction paymentReference={} transactionId={}",
        request.getPaymentReference(),
        request.getTransactionId());

    CoralPayBaseResponse<CoralPayTransactionData> response;
    try {
      response =
          webClient
              .get()
              .uri(
                  uriBuilder -> {
                    uriBuilder.path(CoralPayConstant.PAYMENT_LOOKUP_PATH);
                    if (request.getPaymentReference() != null) {
                      uriBuilder.queryParam("paymentReference", request.getPaymentReference());
                    } else {
                      uriBuilder.queryParam("transactionId", request.getTransactionId());
                    }
                    return uriBuilder.build();
                  })
              .retrieve()
              .bodyToMono(
                  new ParameterizedTypeReference<
                      CoralPayBaseResponse<CoralPayTransactionData>>() {})
              .block();
    } catch (WebClientResponseException e) {
      log.error(
          "CoralPay requeryTransaction HTTP error: status={}, body={}",
          e.getStatusCode(),
          e.getResponseBodyAsString());
      throw new DigitalBankingException(
          "Transaction requery failed", ErrorConstants.VAS_TRANSACTION_NOT_FOUND);
    }
    assertSuccess(response, "requeryTransaction");

    CoralPayTransactionData data = response.getResponseData();
    CoralPayTransactionData.TransactionCustomer tc = data.getCustomer();

    TransactionEnquiryResponse.TransactionCustomer customer = null;
    if (tc != null) {
      customer =
          TransactionEnquiryResponse.TransactionCustomer.builder()
              .customerName(tc.getCustomerName())
              .meterNumber(tc.getMeterNumber())
              .accountNumber(tc.getAccountNumber())
              .canVend(tc.isCanVend())
              .build();
    }

    return TransactionEnquiryResponse.builder()
        .billerName(data.getBillerName())
        .customer(customer)
        .tokenData(mapTokenData(data.getTokenData()))
        .paid(data.isPaid())
        .kct1(data.getKct1())
        .kct2(data.getKct2())
        .paymentReference(data.getPaymentReference())
        .transactionId(data.getTransactionId())
        .vendStatus(data.getVendStatus())
        .narration(data.getNarration())
        .statusCode(data.getStatusCode())
        .amount(data.getAmount())
        .customerMessage(data.getCustomerMessage())
        .orderId(data.getOrderId())
        .date(data.getDate())
        .confirmationTime(data.getConfirmationTime())
        .build();
  }

  @Override
  public VasProvider getProvider() {
    return VasProvider.CORAL_PAY;
  }

  private void assertSuccess(CoralPayBaseResponse<?> response, String operation) {
    if (response == null) {
      log.error("CoralPay {}: received null response", operation);
      throw new DigitalBankingException(
          "No response from CoralPay VAS", ErrorConstants.VAS_PROVIDER_ERROR);
    }
    if (!response.isSuccess()) {
      log.error(
          "CoralPay {}: responseCode={} message={}",
          operation,
          response.getResponseCode(),
          response.getMessage());
      String errorCode = resolveErrorCode(response.getResponseCode(), operation);
      throw new DigitalBankingException(
          response.getMessage() != null ? response.getMessage() : "CoralPay VAS request failed",
          errorCode);
    }
  }

  private String resolveErrorCode(String responseCode, String operation) {
    if (CoralPayConstant.RC_NOT_FOUND.equals(responseCode)) {
      return ErrorConstants.VAS_CUSTOMER_NOT_FOUND;
    }
    if (CoralPayConstant.RC_FAILED.equals(responseCode)) {
      return ErrorConstants.VAS_VEND_FAILED;
    }
    return ErrorConstants.VAS_PROVIDER_ERROR;
  }

  private VendValueResponse mapVendData(CoralPayVendData data) {
    return VendValueResponse.builder()
        .packageName(data.getPackageName())
        .tokenData(mapTokenData(data.getTokenData()))
        .paid(data.isPaid())
        .paymentReference(data.getPaymentReference())
        .transactionId(data.getTransactionId())
        .walletBalance(data.getWalletBalance())
        .vendStatus(data.getVendStatus())
        .narration(data.getNarration())
        .statusCode(data.getStatusCode())
        .amount(data.getAmount())
        .convenienceFee(data.getConvenienceFee())
        .customerMessage(data.getCustomerMessage())
        .build();
  }

  private VendValueResponse.TokenData mapTokenData(CoralPayTokenData tokenData) {
    if (tokenData == null) return null;
    CoralPayStdToken std = tokenData.getStdToken();
    VendValueResponse.StdToken stdToken =
        std == null
            ? null
            : VendValueResponse.StdToken.builder()
                .amount(std.getAmount())
                .receiptNumber(std.getReceiptNumber())
                .tariff(std.getTariff())
                .tax(std.getTax())
                .units(std.getUnits())
                .unitsType(std.getUnitsType())
                .value(std.getValue())
                .build();
    return VendValueResponse.TokenData.builder()
        .stdToken(stdToken)
        .resetToken(tokenData.getResetToken())
        .configureToken(tokenData.getConfigureToken())
        .kct1(tokenData.getKct1())
        .kct2(tokenData.getKct2())
        .build();
  }

  private <A, B> List<B> toList(List<A> source, java.util.function.Function<A, B> mapper) {
    if (source == null) return List.of();
    return source.stream().map(mapper).toList();
  }
}

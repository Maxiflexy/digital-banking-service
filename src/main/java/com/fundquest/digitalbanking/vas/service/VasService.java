package com.fundquest.digitalbanking.vas.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fundquest.digitalbanking.account.service.UserAccountResolver;
import com.fundquest.digitalbanking.exception.DigitalBankingException;
import com.fundquest.digitalbanking.gateway.CbaInvestmentGateway;
import com.fundquest.digitalbanking.gateway.dto.BillPaymentDebitRequest;
import com.fundquest.digitalbanking.onboarding.service.PinValidationService;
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
import com.fundquest.digitalbanking.provider.vas.service.PluggableVasService;
import com.fundquest.digitalbanking.vas.dto.request.VasCustomerLookupRequest;
import com.fundquest.digitalbanking.vas.dto.request.VasPayRequest;
import com.fundquest.digitalbanking.vas.dto.response.FrequentVasItem;
import com.fundquest.digitalbanking.vas.dto.response.VasTransactionDetailResponse;
import com.fundquest.digitalbanking.vas.dto.response.VasTransactionResponse;
import com.fundquest.digitalbanking.vas.entity.VasTransaction;
import com.fundquest.digitalbanking.vas.enumeration.VasTransactionStatus;
import com.fundquest.digitalbanking.vas.mapper.VasBillPaymentMapper;
import com.fundquest.digitalbanking.vas.repository.VasTransactionRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class VasService {

  private final PluggableVasService pluggableVasService;
  private final PinValidationService pinValidationService;
  private final VasTransactionRepository vasTransactionRepository;
  private final UserAccountResolver userAccountResolver;
  private final CbaInvestmentGateway cbaGateway;
  private final VasBillPaymentMapper billPaymentMapper;

  @Value("${app.vas.payment.bypass:false}")
  private boolean paymentBypass;

  @Value("${app.vas.provider:CORAL_PAY}")
  private VasProvider activeProvider;

  public BillerGroupsResponse getBillerGroups() {
    return pluggableVasService.getEngine(activeProvider).getBillerGroups();
  }

  public BillersResponse getBillersByGroup(String groupSlug) {
    return pluggableVasService
        .getEngine(activeProvider)
        .getBillersByGroup(BillersRequest.builder().billerGroupSlug(groupSlug).build());
  }

  public PackagesResponse getPackagesByBiller(String billerSlug) {
    return pluggableVasService
        .getEngine(activeProvider)
        .getPackagesByBiller(PackagesRequest.builder().billerSlug(billerSlug).build());
  }

  public CustomerLookupResponse lookupCustomer(VasCustomerLookupRequest request) {
    if (paymentBypass) {
      log.info(
          "VAS lookup bypass: customerId={} billerSlug={}",
          request.getCustomerId(),
          request.getBillerSlug());
      return CustomerLookupResponse.builder()
          .billerName(request.getBillerSlug())
          .customer(
              CustomerLookupResponse.CustomerInfo.builder()
                  .customerName("SANDBOX TEST USER")
                  .accountNumber(request.getCustomerId())
                  .build())
          .paid(false)
          .orderId(request.getCustomerId())
          .statusCode("00")
          .customerMessage(
              "Bypass mode: customer lookup skipped. Biller: "
                  + request.getBillerSlug()
                  + ", ID: "
                  + request.getCustomerId())
          .build();
    }
    return pluggableVasService
        .getEngine(activeProvider)
        .lookupCustomer(
            CustomerLookupRequest.builder()
                .customerId(request.getCustomerId())
                .orderId(request.getOrderId())
                .billerId(request.getBillerId())
                .billerSlug(request.getBillerSlug())
                .productName(request.getProductName())
                .build());
  }

  public VendValueResponse pay(VasPayRequest request, String paymentReference) {
    if (!StringUtils.hasText(paymentReference)) {
      throw new DigitalBankingException(MSG_VAS_IDEMPOTENCY_KEY_BLANK, VALIDATION_ERROR);
    }
    String userId = getCurrentUserId();
    pinValidationService.verifyAndConsume(request.getPinAuthToken(), userId);

    String billerGroupSlug = inferBillerGroupSlug(request.getPackageSlug());
    String billerSlug = inferBillerSlug(request.getPackageSlug());
    String billerName = inferBillerName(billerSlug);

    log.info(
        "VAS pay: userId={} packageSlug={} amount={} ref={} bypass={}",
        userId,
        request.getPackageSlug(),
        request.getAmount(),
        paymentReference,
        paymentBypass);

    String accountNumber =
        userAccountResolver.requireOwnedAccountNumber(userId, request.getDebitAccountNumber());

    BillPaymentDebitRequest debitRequest =
        billPaymentMapper.toDebitRequest(
            request, accountNumber, paymentReference, billerGroupSlug, billerName);

    String cbaReference;
    try {
      cbaReference = cbaGateway.debitForBillPayment(debitRequest);
    } catch (Exception e) {
      log.error(
          "CBA debit failed for VAS payment: userId={} ref={} amount={} error={}",
          userId,
          paymentReference,
          request.getAmount(),
          e.getMessage());
      throw new DigitalBankingException(MSG_VAS_DEBIT_FAILED, VAS_DEBIT_FAILED);
    }

    VasTransaction tx = new VasTransaction();
    tx.setUserId(userId);
    tx.setPaymentReference(paymentReference);
    tx.setBillerGroupSlug(billerGroupSlug);
    tx.setBillerSlug(billerSlug);
    tx.setBillerName(billerName);
    tx.setPackageSlug(request.getPackageSlug());
    tx.setCustomerId(request.getCustomerId());
    tx.setCustomerName(request.getCustomerName());
    tx.setCustomerAddress(request.getCustomerAddress());
    tx.setPhoneNumber(request.getPhoneNumber());
    tx.setAmount(request.getAmount());
    tx.setCbaReference(cbaReference);
    tx.setStatus(VasTransactionStatus.PENDING);
    tx.setBypass(paymentBypass);
    vasTransactionRepository.save(tx);

    try {
      VendValueResponse response =
          paymentBypass
              ? buildBypassResponse(request, paymentReference)
              : pluggableVasService
                  .getEngine(activeProvider)
                  .vendValue(
                      VendValueRequest.builder()
                          .paymentReference(paymentReference)
                          .customerId(request.getCustomerId())
                          .orderId(request.getOrderId())
                          .packageId(request.getPackageId())
                          .packageSlug(request.getPackageSlug())
                          .channel(request.getChannel())
                          .amount(request.getAmount())
                          .customerName(request.getCustomerName())
                          .phoneNumber(request.getPhoneNumber())
                          .email(request.getEmail())
                          .accountNumber(request.getAccountNumber())
                          .build());

      tx.setTransactionId(response.getTransactionId());
      tx.setPackageName(response.getPackageName());
      tx.setStatusCode(response.getStatusCode());
      tx.setNarration(response.getNarration());
      tx.setCustomerMessage(response.getCustomerMessage());
      tx.setConvenienceFee(response.getConvenienceFee());
      tx.setStatus(
          "CONFIRMED".equals(response.getVendStatus())
              ? VasTransactionStatus.CONFIRMED
              : VasTransactionStatus.FAILED);
      if (response.getTokenData() != null && response.getTokenData().getStdToken() != null) {
        tx.setToken(response.getTokenData().getStdToken().getValue());
        tx.setUnitsPurchased(response.getTokenData().getStdToken().getUnits());
      }
      vasTransactionRepository.save(tx);

      response.setId(tx.getId());
      return response;
    } catch (Exception e) {
      tx.setStatus(VasTransactionStatus.FAILED);
      tx.setNarration(e.getMessage());
      vasTransactionRepository.save(tx);
      throw e;
    }
  }

  private VendValueResponse buildBypassResponse(VasPayRequest request, String paymentReference) {
    String txId = System.currentTimeMillis() + "_BYPASS";
    boolean isElectricity =
        request.getPackageSlug() != null
            && (request.getPackageSlug().endsWith("_PREPAID")
                || request.getPackageSlug().endsWith("_POSTPAID"));

    VendValueResponse.TokenData tokenData = null;
    String customerMessage;

    if (isElectricity) {
      String receiptNumber = "BP" + System.currentTimeMillis();
      String token = String.format("%020d", Math.abs(UUID.randomUUID().getMostSignificantBits()));
      double units = request.getAmount().doubleValue() / 225.0;
      String unitsStr = String.format("%.2f", units);
      String taxStr = String.format("%.2f", request.getAmount().doubleValue() * 0.075);

      tokenData =
          VendValueResponse.TokenData.builder()
              .stdToken(
                  VendValueResponse.StdToken.builder()
                      .value(token)
                      .units(unitsStr)
                      .unitsType("Kwh")
                      .amount(String.valueOf(request.getAmount()))
                      .receiptNumber(receiptNumber)
                      .tariff("B-Non MD")
                      .tax(taxStr)
                      .build())
              .build();

      customerMessage =
          String.format(
              "Your %s payment of NGN %.2f for meter %s was successful.\nToken: %s\nUnits: %s Kwh\nREF: %s",
              request.getPackageSlug(),
              request.getAmount(),
              request.getCustomerId(),
              token,
              unitsStr,
              receiptNumber);
    } else {
      customerMessage =
          String.format(
              "Your payment of NGN %.2f for %s was successful. Ref: %s",
              request.getAmount(), request.getCustomerId(), paymentReference);
    }

    return VendValueResponse.builder()
        .packageName(request.getPackageSlug())
        .tokenData(tokenData)
        .paid(false)
        .paymentReference(paymentReference)
        .transactionId(txId)
        .vendStatus("CONFIRMED")
        .narration("Payment bypass mode — CBA debit pending integration")
        .statusCode("00")
        .amount(request.getAmount())
        .convenienceFee(BigDecimal.ZERO)
        .customerMessage(customerMessage)
        .build();
  }

  private static final java.util.Set<String> DSTV_PACKAGES =
      java.util.Set.of(
          "COMPACT",
          "COMPACT_PLUS",
          "PREMIUM",
          "PREMIUM_ASIA",
          "FAMILY",
          "YANGA",
          "PADI",
          "CONFAM",
          "FRENCH_PLUS",
          "INDIAN",
          "GREAT_WALL",
          "FTA_PLUS",
          "MOBILE",
          "BOX_OFFICE",
          "DSTV_TOP_UP",
          "DSTV_RENEW",
          "COMPACT_YEARLY",
          "COMPACT_PLUS_YEARLY",
          "PREMIUM_YEARLY");

  private String inferBillerGroupSlug(String packageSlug) {
    if (packageSlug == null) return null;
    String s = packageSlug.toUpperCase();
    if (s.endsWith("_PREPAID") || s.endsWith("_POSTPAID")) return "ELECTRIC_DISCO";
    if (s.endsWith("_VTU")
        || s.contains("_DATA_BUNDLE_")
        || s.startsWith("MTN_")
        || s.startsWith("AIRTEL_")
        || s.startsWith("GLO_")
        || s.startsWith("9MOBILE_")) return "AIRTIME_AND_DATA";
    if (s.startsWith("GOTV_")
        || s.startsWith("STARTIMES_")
        || s.contains("WALLET_FUNDING")
        || DSTV_PACKAGES.contains(s)) return "PAY_TV";
    if (s.startsWith("BET9JA_")
        || s.startsWith("SPORTYBET_")
        || s.startsWith("BETKING_")
        || s.startsWith("MSPORT_")
        || s.startsWith("MLOTTO_")
        || s.startsWith("WESTERN_LOTTO_")) return "BETTING_AND_LOTTERY";
    return null;
  }

  private String inferBillerSlug(String packageSlug) {
    if (packageSlug == null) return null;
    String s = packageSlug.toUpperCase();
    // Electricity — prefix before _PREPAID/_POSTPAID is the disco slug (e.g. IKEDC, EKEDC)
    if (s.endsWith("_PREPAID")) return s.replace("_PREPAID", "");
    if (s.endsWith("_POSTPAID")) return s.replace("_POSTPAID", "");
    // Airtime & Data
    if (s.startsWith("MTN_")) return "MTN_NIGERIA";
    if (s.startsWith("AIRTEL_")) return "AIRTEL_NIGERIA";
    if (s.startsWith("GLO_")) return "GLO_MOBILE";
    if (s.startsWith("9MOBILE_")) return "9MOBILE_NIGERIA";
    // Pay TV
    if (DSTV_PACKAGES.contains(s) || s.startsWith("DSTV_")) return "DSTV";
    if (s.startsWith("GOTV_")) return "GOTV";
    if (s.startsWith("STARTIMES_")) return "STARTIMES";
    // Betting
    if (s.startsWith("BET9JA_")) return "BET9JA";
    if (s.startsWith("SPORTYBET_")) return "SPORTYBET";
    if (s.startsWith("BETKING_")) return "BETKING";
    if (s.startsWith("MSPORT_")) return "MSPORT";
    if (s.startsWith("MLOTTO_")) return "MLOTTO";
    if (s.startsWith("WESTERN_LOTTO_")) return "WESTERN_LOTTO";
    return null;
  }

  private String inferBillerName(String billerSlug) {
    if (billerSlug == null) return null;
    return switch (billerSlug) {
      case "MTN_NIGERIA" -> "MTN Nigeria";
      case "AIRTEL_NIGERIA" -> "Airtel Nigeria";
      case "GLO_MOBILE" -> "Glo Mobile";
      case "9MOBILE_NIGERIA" -> "9mobile Nigeria";
      case "IKEDC" -> "IKEDC";
      case "EKEDC" -> "Eko Electricity";
      case "AEDC" -> "Abuja Electricity";
      case "PHED" -> "Port Harcourt Electricity";
      case "EEDC" -> "Enugu Electricity";
      case "IBEDC" -> "Ibadan Electricity";
      case "KEDCO" -> "Kaduna Electricity";
      case "JED" -> "Jos Electricity";
      case "BEDC" -> "Benin Electricity";
      case "DSTV" -> "DSTV";
      case "GOTV" -> "GOtv";
      case "STARTIMES" -> "StarTimes";
      case "BET9JA" -> "Bet9ja";
      case "SPORTYBET" -> "SportyBet";
      case "BETKING" -> "BetKing";
      case "MSPORT" -> "MSport";
      case "MLOTTO" -> "MLotto";
      case "WESTERN_LOTTO" -> "Western Lotto";
      default -> billerSlug;
    };
  }

  public Page<VasTransactionResponse> getHistory(int page, String billerGroupSlug) {
    String userId = getCurrentUserId();
    PageRequest pageable = PageRequest.of(page, 10);
    if (billerGroupSlug != null && !billerGroupSlug.isBlank()) {
      return vasTransactionRepository
          .findByUserIdAndBillerGroupSlugOrderByCreatedAtDesc(userId, billerGroupSlug, pageable)
          .map(this::toResponse);
    }
    return vasTransactionRepository
        .findByUserIdOrderByCreatedAtDesc(userId, pageable)
        .map(this::toResponse);
  }

  private VasTransactionResponse toResponse(VasTransaction tx) {
    return VasTransactionResponse.builder()
        .id(tx.getId())
        .paymentReference(tx.getPaymentReference())
        .transactionId(tx.getTransactionId())
        .billerGroupSlug(tx.getBillerGroupSlug())
        .packageSlug(tx.getPackageSlug())
        .packageName(tx.getPackageName())
        .customerId(tx.getCustomerId())
        .phoneNumber(tx.getPhoneNumber())
        .amount(tx.getAmount())
        .convenienceFee(tx.getConvenienceFee())
        .status(tx.getStatus())
        .statusCode(tx.getStatusCode())
        .customerMessage(tx.getCustomerMessage())
        .createdAt(tx.getCreatedAt())
        .build();
  }

  public TransactionEnquiryResponse requeryTransaction(
      String paymentReference, String transactionId) {
    return pluggableVasService
        .getEngine(activeProvider)
        .requeryTransaction(
            TransactionEnquiryRequest.builder()
                .paymentReference(paymentReference)
                .transactionId(transactionId)
                .build());
  }

  public VasTransactionDetailResponse getTransactionDetail(String id) {
    String userId = getCurrentUserId();
    VasTransaction tx =
        vasTransactionRepository
            .findByIdAndUserId(id, userId)
            .orElseThrow(
                () ->
                    new DigitalBankingException(
                        "Transaction not found", VAS_TRANSACTION_NOT_FOUND));
    return VasTransactionDetailResponse.builder()
        .id(tx.getId())
        .paymentReference(tx.getPaymentReference())
        .transactionId(tx.getTransactionId())
        .transactionType(inferTransactionType(tx.getBillerGroupSlug(), tx.getPackageSlug()))
        .billerGroupSlug(tx.getBillerGroupSlug())
        .billerSlug(tx.getBillerSlug())
        .billerName(tx.getBillerName())
        .packageSlug(tx.getPackageSlug())
        .packageName(tx.getPackageName())
        .customerId(tx.getCustomerId())
        .customerName(tx.getCustomerName())
        .customerAddress(tx.getCustomerAddress())
        .phoneNumber(tx.getPhoneNumber())
        .amount(tx.getAmount())
        .convenienceFee(tx.getConvenienceFee())
        .status(tx.getStatus())
        .statusCode(tx.getStatusCode())
        .narration(tx.getNarration())
        .customerMessage(tx.getCustomerMessage())
        .token(tx.getToken())
        .unitsPurchased(tx.getUnitsPurchased())
        .createdAt(tx.getCreatedAt())
        .build();
  }

  private String inferTransactionType(String billerGroupSlug, String packageSlug) {
    if (billerGroupSlug == null) return "Bill Payment";
    return switch (billerGroupSlug) {
      case "AIRTIME_AND_DATA" -> {
        if (packageSlug != null && packageSlug.toUpperCase().contains("DATA"))
          yield "Data Purchase";
        yield "Airtime Purchase";
      }
      case "ELECTRIC_DISCO" -> "Electricity Purchase";
      case "PAY_TV" -> "Cable TV Subscription";
      case "BETTING_AND_LOTTERY" -> "Betting Top-up";
      case "EDUCATION" -> "Education Payment";
      case "INSURANCE" -> "Insurance Payment";
      case "TAX_PAYMENTS" -> "Tax Payment";
      case "TRANSPORT_AND_TOLL_PAYMENT" -> "Transport & Toll Payment";
      case "SUBSCRIPTIONS" -> "Subscription";
      default -> "Bill Payment";
    };
  }

  public List<FrequentVasItem> getFrequent(String billerGroupSlug) {
    String userId = getCurrentUserId();
    return vasTransactionRepository.findTop3Frequent(userId, billerGroupSlug).stream()
        .map(
            row ->
                FrequentVasItem.builder()
                    .customerId(row.getCustomerId())
                    .billerGroupSlug(row.getBillerGroupSlug())
                    .billerSlug(row.getBillerSlug())
                    .billerName(row.getBillerName())
                    .count(row.getCnt())
                    .build())
        .toList();
  }
}

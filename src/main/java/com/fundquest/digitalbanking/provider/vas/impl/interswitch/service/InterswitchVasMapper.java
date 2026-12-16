package com.fundquest.digitalbanking.provider.vas.impl.interswitch.service;

import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.request.ISWPaymentRequest;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.request.ISWValidateCustomerRequest;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.request.ISWValidateCustomerRequest.ISWCustomerEntry;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWCategoriesResponse;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWPaymentItem;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWPaymentItemsResponse;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWPaymentResponse;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWServicesResponse;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWTransactionStatusResponse;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWValidationResponse;
import com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response.ISWValidationResponse.ISWCustomerValidation;
import com.fundquest.digitalbanking.provider.vas.model.request.CustomerLookupRequest;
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
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

/**
 * Translates between the provider-agnostic VAS model and Interswitch QuickTeller wire types.
 *
 * <p>All slug normalisation, kobo↔naira conversions, and field mapping live here so
 * InterswitchVasService stays focused on HTTP and error handling. The slug layer ensures the
 * frontend sends and receives the same human-readable identifiers (e.g. "AIRTIME_AND_DATA",
 * "MTN_NIGERIA") regardless of which backend provider is active.
 */
@Component
public class InterswitchVasMapper {

  // ── Group slug ↔ Interswitch category ID ─────────────────────────────────
  // Maintained here so adding a new ISW category is a one-line change.

  private static final Map<Long, String> GROUP_ID_TO_SLUG =
      Map.ofEntries(
          Map.entry(1L, "ELECTRIC_DISCO"),
          Map.entry(2L, "PAY_TV"),
          Map.entry(3L, "STATE_PAYMENTS"),
          Map.entry(4L, "AIRTIME_AND_DATA"),
          Map.entry(7L, "DONATIONS"),
          Map.entry(8L, "PHONE_BILLS"),
          Map.entry(9L, "SUBSCRIPTIONS"),
          Map.entry(11L, "EMBASSY_PAYMENTS"),
          Map.entry(12L, "TAX_PAYMENTS"),
          Map.entry(13L, "INSURANCE"),
          Map.entry(14L, "OTHERS"),
          Map.entry(15L, "AIRLINES"),
          Map.entry(16L, "TRANSPORT_AND_TOLL_PAYMENT"),
          Map.entry(17L, "PRODUCTS_AND_SERVICES"),
          Map.entry(18L, "FUNDS_TRANSFER"),
          Map.entry(19L, "MICROFINANCE"),
          Map.entry(20L, "MOBILE_MONEY"),
          Map.entry(22L, "EDUCATION"),
          Map.entry(23L, "ENTERTAINMENT_AND_LIFESTYLE"),
          Map.entry(24L, "COLLECTIONS"),
          Map.entry(25L, "TRANSFER_MONEY"),
          Map.entry(26L, "RECEIVE_MONEY"),
          Map.entry(27L, "RELIGIOUS_INSTITUTIONS"),
          Map.entry(28L, "BETTING_AND_LOTTERY"),
          Map.entry(30L, "GOVERNMENT_COLLECTIONS"));

  // Reverse: slug → ISW category ID (used when frontend passes groupSlug back)
  private static final Map<String, Long> GROUP_SLUG_TO_ID;

  static {
    Map<String, Long> reverse = new ConcurrentHashMap<>();
    GROUP_ID_TO_SLUG.forEach((id, slug) -> reverse.put(slug, id));
    GROUP_SLUG_TO_ID = Map.copyOf(reverse);
  }

  // ── Biller slug cache ─────────────────────────────────────────────────────
  // Populated when getBillersByGroup is called; reused when getPackagesByBiller
  // receives a human-readable slug instead of a numeric ID.
  private final ConcurrentHashMap<String, Long> billerSlugToId = new ConcurrentHashMap<>();

  // ── Group ID resolution ───────────────────────────────────────────────────

  /** Resolves a groupSlug ("AIRTIME_AND_DATA" or "4") to an Interswitch category ID. */
  public Long resolveGroupId(String groupSlug) {
    if (groupSlug == null || groupSlug.isBlank()) return null;
    Long mapped = GROUP_SLUG_TO_ID.get(groupSlug);
    if (mapped != null) return mapped;
    return parseLong(groupSlug);
  }

  /** Resolves a billerSlug ("MTN_NIGERIA" or "1322") to an Interswitch biller ID. */
  public Long resolveBillerId(String billerSlug) {
    if (billerSlug == null || billerSlug.isBlank()) return null;
    Long cached = billerSlugToId.get(billerSlug);
    if (cached != null) return cached;
    return parseLong(billerSlug);
  }

  // ── Inbound: generic request → ISW wire request ──────────────────────────

  public ISWValidateCustomerRequest toValidateRequest(
      CustomerLookupRequest request, String terminalId) {
    return ISWValidateCustomerRequest.builder()
        .customers(
            List.of(
                ISWCustomerEntry.builder()
                    .paymentCode(request.getProductName())
                    .customerId(request.getCustomerId())
                    .build()))
        .terminalId(terminalId)
        .build();
  }

  public ISWPaymentRequest toPaymentRequest(VendValueRequest request, String terminalId) {
    return ISWPaymentRequest.builder()
        .terminalId(terminalId)
        .paymentCode(request.getPackageSlug())
        .customerId(request.getCustomerId())
        .customerMobile(request.getPhoneNumber())
        .customerEmail(request.getEmail())
        .amount(toKobo(request.getAmount()))
        .requestReference(toIswRef(request.getPaymentReference()))
        .build();
  }

  // ── Outbound: ISW wire response → generic response ────────────────────────

  public BillerGroupsResponse toBillerGroups(ISWCategoriesResponse response) {
    List<BillerGroupItem> groups =
        toList(
            response.getBillerCategories(),
            cat ->
                BillerGroupItem.builder()
                    .id(cat.getId())
                    // Use stable human-readable slug so frontend payload never changes
                    .slug(GROUP_ID_TO_SLUG.getOrDefault(cat.getId(), slugify(cat.getName())))
                    .name(cat.getName())
                    .build());
    return BillerGroupsResponse.builder().groups(groups).build();
  }

  public BillersResponse toBillers(ISWServicesResponse response) {
    List<BillerItem> billers =
        response.getBillerList() == null || response.getBillerList().getCategory() == null
            ? List.of()
            : response.getBillerList().getCategory().stream()
                .flatMap(
                    cat ->
                        cat.getBillers() == null
                            ? Stream.empty()
                            : cat.getBillers().stream()
                                .map(
                                    b -> {
                                      String slug = slugify(b.getName());
                                      // Cache slug → ISW biller ID for reverse lookup in packages
                                      billerSlugToId.put(slug, b.getId());
                                      return BillerItem.builder()
                                          .id(b.getId())
                                          .name(b.getName())
                                          // "MTN NIGERIA" → "MTN_NIGERIA" matches CoralPay
                                          .slug(slug)
                                          .groupId(b.getCategoryId())
                                          .skipValidation(
                                              b.getPageFlowInfo() == null
                                                  || !b.getPageFlowInfo().isPerformInquiry())
                                          .build();
                                    }))
                .toList();
    return BillersResponse.builder().billers(billers).build();
  }

  public PackagesResponse toPackages(ISWPaymentItemsResponse response) {
    List<PackageItem> packages =
        toList(
            response.getPaymentItems(),
            item ->
                PackageItem.builder()
                    .id(parseLong(item.getId()))
                    .name(item.getName())
                    // PaymentCode is the stable key Interswitch uses for lookup and payment
                    .slug(item.getPaymentCode())
                    .amount(resolveAmount(item))
                    .billerId(parseLong(item.getBillerId()))
                    .build());
    return PackagesResponse.builder().packages(packages).build();
  }

  public CustomerLookupResponse fromValidationResponse(
      ISWValidationResponse response, String paymentCode) {
    ISWCustomerValidation customer =
        response.getCustomers() != null && !response.getCustomers().isEmpty()
            ? response.getCustomers().get(0)
            : null;

    BigDecimal minPayable =
        customer != null && customer.getAmount() != null && customer.getAmount() > 0
            ? fromKobo(customer.getAmount())
            : null;

    return CustomerLookupResponse.builder()
        .customer(
            customer == null
                ? null
                : CustomerLookupResponse.CustomerInfo.builder()
                    .customerName(customer.getFullName())
                    .address(customer.getAddress())
                    .build())
        .minPayableAmount(minPayable)
        .orderId(paymentCode)
        .statusCode("00")
        .build();
  }

  public VendValueResponse fromPaymentResponse(
      ISWPaymentResponse response, VendValueRequest request) {
    boolean success = InterswitchConstant.RC_SUCCESS.equals(response.getResponseCode());
    return VendValueResponse.builder()
        .transactionId(response.getTransactionRef())
        .paymentReference(request.getPaymentReference())
        .vendStatus(success ? "CONFIRMED" : "FAILED")
        .statusCode(success ? "00" : response.getResponseCode())
        .narration(response.getResponseDescription())
        .amount(fromKoboString(response.getApprovedAmount()))
        .convenienceFee(BigDecimal.ZERO)
        .tokenData(buildTokenData(response))
        .customerMessage(buildCustomerMessage(request, response))
        .paid(success)
        .build();
  }

  public TransactionEnquiryResponse fromStatusResponse(ISWTransactionStatusResponse response) {
    boolean success = InterswitchConstant.RC_SUCCESS.equals(response.getTransactionResponseCode());
    boolean completed = InterswitchConstant.STATUS_COMPLETED.equals(response.getStatus());
    return TransactionEnquiryResponse.builder()
        .transactionId(response.getTransactionRef())
        .paymentReference(response.getRequestReference())
        .vendStatus(completed && success ? "CONFIRMED" : "FAILED")
        .statusCode(success ? "00" : response.getTransactionResponseCode())
        .amount(fromKoboString(response.getAmount()))
        .paid(completed && success)
        .build();
  }

  // ── Validation helpers ────────────────────────────────────────────────────

  public boolean isCustomerValid(ISWValidationResponse response) {
    if (response.getCustomers() == null || response.getCustomers().isEmpty()) return false;
    return InterswitchConstant.RC_SUCCESS.equals(response.getCustomers().get(0).getResponseCode());
  }

  public String customerResponseCode(ISWValidationResponse response) {
    if (response.getCustomers() == null || response.getCustomers().isEmpty()) return "NONE";
    return response.getCustomers().get(0).getResponseCode();
  }

  // ── Private helpers ───────────────────────────────────────────────────────

  /**
   * Converts a display name to a stable uppercase slug. "MTN NIGERIA" → "MTN_NIGERIA", "9mobile
   * Nigeria" → "9MOBILE_NIGERIA"
   */
  private static String slugify(String name) {
    if (name == null) return "";
    return name.toUpperCase().replaceAll("[^A-Z0-9]+", "_").replaceAll("^_+|_+$", "");
  }

  private VendValueResponse.TokenData buildTokenData(ISWPaymentResponse response) {
    if (response.getRechargePIN() == null && response.getAdditionalInfo() == null) return null;
    Map<String, String> info = response.getAdditionalInfo();
    VendValueResponse.StdToken stdToken =
        VendValueResponse.StdToken.builder()
            .value(response.getRechargePIN())
            .receiptNumber(info != null ? info.get("Receipt Number") : null)
            .units(info != null ? info.get("Units") : null)
            .tax(info != null ? info.get("Tax") : null)
            .build();
    return VendValueResponse.TokenData.builder().stdToken(stdToken).build();
  }

  private String buildCustomerMessage(VendValueRequest request, ISWPaymentResponse response) {
    if (response.getRechargePIN() != null) {
      return String.format(
          "Token: %s | Units: %s | Ref: %s",
          response.getRechargePIN(),
          response.getAdditionalInfo() != null
              ? response.getAdditionalInfo().getOrDefault("Units", "N/A")
              : "N/A",
          request.getPaymentReference());
    }
    return String.format(
        "Payment of NGN %.2f successful. Ref: %s",
        request.getAmount(), request.getPaymentReference());
  }

  private BigDecimal resolveAmount(ISWPaymentItem item) {
    if (!item.isAmountFixed() || item.getAmount() == null || item.getAmount().isBlank())
      return null;
    try {
      long kobo = Long.parseLong(item.getAmount());
      return kobo > 0 ? fromKobo(kobo) : null;
    } catch (NumberFormatException e) {
      return null;
    }
  }

  /**
   * Derives a max-20-char reference for Interswitch from our internal FQ-VAS-{32} reference. Strips
   * the "FQ-VAS-" prefix and takes the first 20 chars of the UUID portion.
   */
  public static String toIswRef(String paymentReference) {
    if (paymentReference == null) return null;
    String stripped =
        paymentReference.startsWith("FQ-VAS-") ? paymentReference.substring(7) : paymentReference;
    return stripped.length() <= 20 ? stripped : stripped.substring(0, 20);
  }

  static String toKobo(BigDecimal naira) {
    return naira.multiply(BigDecimal.valueOf(100)).toBigInteger().toString();
  }

  static BigDecimal fromKobo(long kobo) {
    return BigDecimal.valueOf(kobo).divide(BigDecimal.valueOf(100));
  }

  static BigDecimal fromKoboString(String kobo) {
    if (kobo == null || kobo.isBlank()) return BigDecimal.ZERO;
    try {
      return fromKobo(Long.parseLong(kobo));
    } catch (NumberFormatException e) {
      return BigDecimal.ZERO;
    }
  }

  static Long parseLong(String value) {
    if (value == null || value.isBlank()) return null;
    try {
      return Long.parseLong(value);
    } catch (NumberFormatException e) {
      return null;
    }
  }

  private <A, B> List<B> toList(List<A> source, java.util.function.Function<A, B> mapper) {
    if (source == null) return List.of();
    return source.stream().map(mapper).toList();
  }
}

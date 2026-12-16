package com.fundquest.digitalbanking.vas.service;

import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.vas.dto.response.VasTransactionFeedDetail;
import com.fundquest.digitalbanking.vas.dto.response.VasTransactionFeedItem;
import com.fundquest.digitalbanking.vas.dto.response.VasTransactionFeedPage;
import com.fundquest.digitalbanking.vas.entity.VasTransaction;
import com.fundquest.digitalbanking.vas.enumeration.VasTransactionStatus;
import com.fundquest.digitalbanking.vas.repository.VasTransactionRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VasTransactionFeedService {

  private final VasTransactionRepository vasTransactionRepository;
  private final UserRepository userRepository;

  public VasTransactionFeedPage search(
      OffsetDateTime from,
      OffsetDateTime to,
      VasTransactionStatus status,
      String reference,
      String userId,
      int page,
      int size) {
    Specification<VasTransaction> spec =
        (root, query, cb) -> {
          List<Predicate> predicates = new ArrayList<>();
          predicates.add(cb.isFalse(root.get("deleted")));
          predicates.add(cb.isFalse(root.get("bypass")));
          if (from != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
          }
          if (to != null) {
            predicates.add(cb.lessThan(root.get("createdAt"), to));
          }
          if (status != null) {
            predicates.add(cb.equal(root.get("status"), status));
          }
          if (StringUtils.isNotBlank(reference)) {
            String value = reference.trim();
            predicates.add(
                cb.or(
                    cb.equal(root.get("paymentReference"), value),
                    cb.equal(root.get("transactionId"), value),
                    cb.equal(root.get("cbaReference"), value)));
          }
          if (StringUtils.isNotBlank(userId)) {
            predicates.add(cb.equal(root.get("userId"), userId.trim()));
          }
          return cb.and(predicates.toArray(Predicate[]::new));
        };

    Page<VasTransaction> result =
        vasTransactionRepository.findAll(
            spec,
            PageRequest.of(
                page, size, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))));
    return VasTransactionFeedPage.builder()
        .content(result.getContent().stream().map(this::toFeedItem).toList())
        .page(result.getNumber())
        .size(result.getSize())
        .totalElements(result.getTotalElements())
        .totalPages(result.getTotalPages())
        .build();
  }

  public Optional<VasTransactionFeedDetail> findDetail(String idOrReference) {
    String value = idOrReference.trim();
    Specification<VasTransaction> spec =
        (root, query, cb) ->
            cb.and(
                cb.isFalse(root.get("deleted")),
                cb.isFalse(root.get("bypass")),
                cb.or(
                    cb.equal(root.get("id"), value),
                    cb.equal(root.get("paymentReference"), value)));
    List<VasTransaction> matches =
        vasTransactionRepository.findAll(spec, Sort.by(Sort.Order.desc("createdAt")));
    return matches.stream()
        .filter(t -> value.equals(t.getId()))
        .findFirst()
        .or(() -> matches.stream().findFirst())
        .map(this::toDetail);
  }

  private VasTransactionFeedDetail toDetail(VasTransaction t) {
    User user = t.getUserId() == null ? null : userRepository.findById(t.getUserId()).orElse(null);
    String userName =
        user == null
            ? null
            : StringUtils.trimToNull(
                StringUtils.defaultString(user.getFirstName())
                    + " "
                    + StringUtils.defaultString(user.getLastName()));
    return VasTransactionFeedDetail.builder()
        .id(t.getId())
        .paymentReference(t.getPaymentReference())
        .transactionId(t.getTransactionId())
        .cbaReference(t.getCbaReference())
        .userId(t.getUserId())
        .userName(userName)
        .userPhoneNumber(user != null ? user.getPhoneNumber() : null)
        .billType(billType(t.getBillerGroupSlug(), t.getPackageSlug()))
        .billerName(t.getBillerName())
        .packageName(t.getPackageName())
        .customerId(t.getCustomerId())
        .customerName(t.getCustomerName())
        .customerAddress(t.getCustomerAddress())
        .phoneNumber(t.getPhoneNumber())
        .amount(t.getAmount())
        .convenienceFee(t.getConvenienceFee())
        .token(t.getToken())
        .unitsPurchased(t.getUnitsPurchased())
        .status(t.getStatus() != null ? t.getStatus().name() : null)
        .statusCode(t.getStatusCode())
        .narration(t.getNarration())
        .customerMessage(t.getCustomerMessage())
        .createdAt(t.getCreatedAt())
        .updatedAt(t.getUpdatedAt())
        .build();
  }

  private VasTransactionFeedItem toFeedItem(VasTransaction t) {
    return VasTransactionFeedItem.builder()
        .id(t.getId())
        .paymentReference(t.getPaymentReference())
        .transactionId(t.getTransactionId())
        .cbaReference(t.getCbaReference())
        .userId(t.getUserId())
        .billType(billType(t.getBillerGroupSlug(), t.getPackageSlug()))
        .billerName(t.getBillerName())
        .packageName(t.getPackageName())
        .customerId(t.getCustomerId())
        .customerName(t.getCustomerName())
        .phoneNumber(t.getPhoneNumber())
        .amount(t.getAmount())
        .convenienceFee(t.getConvenienceFee())
        .status(t.getStatus() != null ? t.getStatus().name() : null)
        .statusCode(t.getStatusCode())
        .narration(t.getNarration())
        .customerMessage(t.getCustomerMessage())
        .createdAt(t.getCreatedAt())
        .updatedAt(t.getUpdatedAt())
        .build();
  }

  private String billType(String billerGroupSlug, String packageSlug) {
    if (billerGroupSlug == null) {
      return "OTHER";
    }
    return switch (billerGroupSlug) {
      case "AIRTIME_AND_DATA" ->
          packageSlug != null && packageSlug.toUpperCase(Locale.ROOT).contains("DATA_BUNDLE")
              ? "DATA"
              : "AIRTIME";
      case "ELECTRIC_DISCO" -> "ELECTRICITY";
      case "PAY_TV" -> "CABLE_TV";
      case "BETTING_AND_LOTTERY" -> "BETTING";
      default -> "OTHER";
    };
  }
}

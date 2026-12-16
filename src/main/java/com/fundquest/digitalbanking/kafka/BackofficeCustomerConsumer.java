package com.fundquest.digitalbanking.kafka;

import com.fundquest.digitalbanking.kafka.dto.BackofficeCustomerProvisionedEvent;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.entity.UserAddress;
import com.fundquest.digitalbanking.models.entity.UserNextOfKin;
import com.fundquest.digitalbanking.models.entity.UserTier3Identity;
import com.fundquest.digitalbanking.models.enumeration.AddressStatus;
import com.fundquest.digitalbanking.models.enumeration.Gender;
import com.fundquest.digitalbanking.models.enumeration.IdentityDocumentType;
import com.fundquest.digitalbanking.models.enumeration.NextOfKinRelationship;
import com.fundquest.digitalbanking.models.enumeration.UserRole;
import com.fundquest.digitalbanking.models.enumeration.UserStatus;
import com.fundquest.digitalbanking.repository.UserAddressRepository;
import com.fundquest.digitalbanking.repository.UserNextOfKinRepository;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.repository.UserTier3IdentityRepository;
import com.fundquest.digitalbanking.util.RegistrationHelper;
import com.fundquest.kafka.topic.FundquestTopics;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class BackofficeCustomerConsumer {

  private final UserRepository userRepository;
  private final UserAddressRepository userAddressRepository;
  private final UserNextOfKinRepository userNextOfKinRepository;
  private final UserTier3IdentityRepository userTier3IdentityRepository;
  private final PasswordEncoder passwordEncoder;

  @KafkaListener(
      topics = FundquestTopics.BACKOFFICE_CUSTOMER_PROVISIONED,
      groupId = "${spring.application.name}")
  @Transactional
  public void onBackofficeCustomerProvisioned(BackofficeCustomerProvisionedEvent event) {
    log.info(
        "Consuming BackofficeCustomerProvisionedEvent: cbaCustomerId={} phone={}",
        event.getCbaCustomerId(),
        maskPhone(event.getPhoneNumber()));

    if (event.getCbaCustomerId() == null || !StringUtils.hasText(event.getPhoneNumber())) {
      log.warn("Skipping backoffice provisioned event — missing cbaCustomerId or phoneNumber");
      return;
    }

    // If already exists by cbaCustomerId, skip — already onboarded or previously provisioned
    Optional<User> byCbaId = userRepository.findByCbaCustomerId(event.getCbaCustomerId());
    if (byCbaId.isPresent()) {
      log.info(
          "User already exists for cbaCustomerId={}, skipping provisioning",
          event.getCbaCustomerId());
      return;
    }

    String phoneNumber = RegistrationHelper.normalizePhoneNumber(event.getPhoneNumber());

    // If already exists by phone, link their CBA details and return
    Optional<User> byPhone = userRepository.findByPhoneNumber(phoneNumber);
    if (byPhone.isPresent()) {
      User existing = byPhone.get();
      existing.setCbaCustomerId(event.getCbaCustomerId());
      existing.setCbaCustomerCode(event.getCbaCustomerCode());
      userRepository.save(existing);
      log.info("Linked cbaCustomerId={} to existing user by phone", event.getCbaCustomerId());
      return;
    }

    User user = new User();
    if (StringUtils.hasText(event.getCustomerPublicId())) {
      user.setId(event.getCustomerPublicId());
    }
    user.setCbaCustomerId(event.getCbaCustomerId());
    user.setCbaCustomerCode(event.getCbaCustomerCode());
    user.setFirstName(event.getFirstName());
    user.setMiddleName(event.getMiddleName());
    user.setLastName(event.getLastName());
    user.setPhoneNumber(phoneNumber);
    user.setEmail(StringUtils.hasText(event.getEmail()) ? event.getEmail().toLowerCase() : null);
    user.setBvn(event.getBvn());
    user.setNin(event.getNin());
    user.setDateOfBirth(event.getDateOfBirth());
    user.setGender(resolveGender(event.getGender()));
    user.setNationality(event.getNationality());
    user.setStateOfOrigin(event.getStateOfOrigin());
    user.setLgaOfOrigin(event.getLgaOfOrigin());
    user.setStatus(UserStatus.ACTIVE);
    user.setRole(UserRole.CUSTOMER);
    user.setOnboardingComplete(false);
    user.setBackofficeProvisioned(true);
    user.setPhoneVerified(true);
    user.setEmailVerified(false);
    user.setBvnVerified(event.getBvn() != null);
    user.setNinVerified(event.getNin() != null);
    user.setLocationConsentGranted(false);
    if (StringUtils.hasText(event.getPassword())) {
      user.setPassword(passwordEncoder.encode(event.getPassword()));
    }

    User saved = userRepository.save(user);
    saveAddress(saved.getId(), event.getAddress());
    saveNextOfKin(saved.getId(), event.getNextOfKin());
    saveIdentity(saved.getId(), event);
    log.info(
        "Provisioned mobile user record for cbaCustomerId={} cbaCustomerCode={}",
        event.getCbaCustomerId(),
        event.getCbaCustomerCode());
  }

  // Staff captured and approved this address when onboarding the tier 3 customer
  private void saveAddress(String userId, BackofficeCustomerProvisionedEvent.Address source) {
    if (source == null) return;
    String line = joinNonBlank(source.getAddress(), source.getCity());
    if (!StringUtils.hasText(line)
        || !StringUtils.hasText(source.getState())
        || !StringUtils.hasText(source.getLga())) {
      log.warn("Skipping address for userId={}: address, state or lga missing", userId);
      return;
    }
    UserAddress address = new UserAddress();
    address.setUserId(userId);
    address.setAddress(line);
    address.setState(source.getState());
    address.setLga(source.getLga());
    address.setAddressVerified(true);
    address.setAddressStatus(AddressStatus.VERIFIED);
    userAddressRepository.save(address);
  }

  // These columns are NOT NULL in user_next_of_kin; an incomplete record is skipped, not guessed
  private void saveNextOfKin(String userId, BackofficeCustomerProvisionedEvent.NextOfKin source) {
    if (source == null) return;
    NextOfKinRelationship relationship =
        parseEnum(NextOfKinRelationship.class, source.getRelationship());
    Gender gender = resolveGender(source.getGender());
    String line = joinNonBlank(source.getAddress(), source.getCity());
    List<String> missing = new ArrayList<>();
    if (!StringUtils.hasText(source.getFullName())) missing.add("fullName");
    if (!StringUtils.hasText(source.getPhoneNumber())) missing.add("phoneNumber");
    if (relationship == null) missing.add("relationship");
    if (gender == null) missing.add("gender");
    if (!StringUtils.hasText(line)) missing.add("address");
    if (!StringUtils.hasText(source.getState())) missing.add("state");
    if (!missing.isEmpty()) {
      log.warn("Skipping next of kin for userId={}: missing {}", userId, missing);
      return;
    }
    UserNextOfKin kin = new UserNextOfKin();
    kin.setUserId(userId);
    kin.setFullName(source.getFullName());
    kin.setPhoneNumber(source.getPhoneNumber());
    kin.setRelationship(relationship);
    kin.setGender(gender);
    kin.setAddress(line);
    kin.setState(source.getState());
    kin.setEmail(StringUtils.hasText(source.getEmail()) ? source.getEmail().toLowerCase() : null);
    kin.setDateOfBirth(source.getDateOfBirth());
    userNextOfKinRepository.save(kin);
  }

  private void saveIdentity(String userId, BackofficeCustomerProvisionedEvent event) {
    BackofficeCustomerProvisionedEvent.IdentityDocument document = event.getIdentityDocument();
    if (document == null && event.getPoliticallyExposed() == null) return;
    UserTier3Identity identity = new UserTier3Identity();
    identity.setUserId(userId);
    identity.setIsPolitician(event.getPoliticallyExposed());
    if (document != null) {
      identity.setIdentityType(parseEnum(IdentityDocumentType.class, document.getType()));
      identity.setIdentityNumber(document.getIdentityNumber());
      identity.setDateOfIssuance(document.getIssuanceDate());
      identity.setDateOfExpiry(document.getExpiryDate());
      identity.setDocumentFileName(document.getFileName());
      identity.setDocumentFileUrl(document.getFileUrl());
    }
    // Already tier 3 from backoffice; no upgrade in flight
    identity.setUpgradePending(false);
    identity.setTier3UpgradeStatus(AddressStatus.VERIFIED);
    userTier3IdentityRepository.save(identity);
  }

  private <E extends Enum<E>> E parseEnum(Class<E> type, String value) {
    if (!StringUtils.hasText(value)) return null;
    try {
      return Enum.valueOf(type, value.trim().toUpperCase());
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  private String joinNonBlank(String... parts) {
    String joined =
        Stream.of(parts)
            .filter(StringUtils::hasText)
            .map(String::trim)
            .collect(Collectors.joining(", "));
    return joined.isEmpty() ? null : joined;
  }

  private Gender resolveGender(String gender) {
    if (!StringUtils.hasText(gender)) return null;
    try {
      return Gender.valueOf(gender.toUpperCase());
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  private String maskPhone(String phone) {
    if (phone == null || phone.length() < 4) return "N/A";
    return "*".repeat(phone.length() - 4) + phone.substring(phone.length() - 4);
  }
}

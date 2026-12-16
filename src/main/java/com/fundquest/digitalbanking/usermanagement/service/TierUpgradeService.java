package com.fundquest.digitalbanking.usermanagement.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fasterxml.jackson.databind.JsonNode;
import com.fundquest.digitalbanking.account.service.UserAccountResolver;
import com.fundquest.digitalbanking.exception.IdentityVerificationException;
import com.fundquest.digitalbanking.exception.RegistrationException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.identityverification.dto.response.IdentityVerificationResponse;
import com.fundquest.digitalbanking.identityverification.dto.response.InternalDocumentUploadResponse;
import com.fundquest.digitalbanking.identityverification.service.IdentityVerificationService;
import com.fundquest.digitalbanking.kafka.dto.TierUpgradeRequestedEvent;
import com.fundquest.digitalbanking.kafka.outbox.OutboxService;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.entity.UserAddress;
import com.fundquest.digitalbanking.models.entity.UserNextOfKin;
import com.fundquest.digitalbanking.models.entity.UserTier3Identity;
import com.fundquest.digitalbanking.models.enumeration.AccountTier;
import com.fundquest.digitalbanking.models.enumeration.AddressDocumentType;
import com.fundquest.digitalbanking.models.enumeration.AddressStatus;
import com.fundquest.digitalbanking.repository.UserAddressRepository;
import com.fundquest.digitalbanking.repository.UserNextOfKinRepository;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.repository.UserTier3IdentityRepository;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccount;
import com.fundquest.digitalbanking.usermanagement.dto.request.AddressDocumentUploadRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.AddressSubmissionRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.AddressSuggestRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.NextOfKinSubmitRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ReverseGeocodeRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.Tier3IdentityDocumentUploadRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.Tier3IdentitySubmitRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.TierUpgradeIdentityConsentRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.TierUpgradeVerificationRequest;
import com.fundquest.digitalbanking.usermanagement.dto.response.*;
import com.fundquest.digitalbanking.usermanagement.dto.response.NextOfKinSubmitResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.Tier3IdentityDocumentUploadResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.Tier3IdentitySubmitResponse;
import com.fundquest.digitalbanking.usermanagement.mapper.TierUpgradeMapper;
import com.fundquest.digitalbanking.usermanagement.util.AddressVerificationUtil;
import com.fundquest.digitalbanking.usermanagement.util.Tier3IdentityVerificationUtil;
import com.fundquest.digitalbanking.util.RedisCacheUtil;
import com.fundquest.kafka.topic.FundquestTopics;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class TierUpgradeService {

  private final UserRepository userRepository;
  private final UserAccountResolver userAccountResolver;
  private final IdentityVerificationService identityVerificationService;
  private final UserAddressRepository userAddressRepository;
  private final UserTier3IdentityRepository tier3IdentityRepository;
  private final TierUpgradeMapper mapper;
  private final RedisCacheUtil cacheUtil;
  private final UserNextOfKinRepository nextOfKinRepository;
  private final AddressVerificationUtil addressVerificationUtil;
  private final Tier3IdentityVerificationUtil tier3IdentityVerificationUtil;
  private final OutboxService outboxService;

  @Transactional(readOnly = true)
  public TierUpgradeStatusResponse getTierUpgradeStatus() {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    boolean bvnVerified = Boolean.TRUE.equals(user.getBvnVerified());
    boolean ninVerified = Boolean.TRUE.equals(user.getNinVerified());

    UserAddress userAddress = userAddressRepository.findByUserId(userId).orElse(null);

    return mapper.toStatusResponse(bvnVerified, ninVerified, userAddress);
  }

  @Transactional
  public TierUpgradeVerificationResponse verifyIdentity(TierUpgradeVerificationRequest request) {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    boolean isBvnRequest = request.getBvn() != null;
    boolean isNinRequest = request.getNin() != null;

    if (!isBvnRequest && !isNinRequest) {
      throw new IdentityVerificationException(
          MSG_IDENTITY_VERIFICATION_INPUT_MISSING, IDENTITY_VERIFICATION_INPUT_MISSING);
    }

    if (isBvnRequest) {
      return processBvnVerification(request.getBvn(), user);
    } else {
      return processNinVerification(request.getNin(), user);
    }
  }

  @Transactional(readOnly = true)
  public List<String> getStates() {
    log.info("Fetching states for tier upgrade flow");
    return identityVerificationService.getStates();
  }

  @Transactional(readOnly = true)
  public LgasResponse getLgas(String state) {
    log.info("Fetching LGAs for state: {}", state);
    return identityVerificationService.getLgas(state);
  }

  public ReverseGeocodeResponse reverseGeocode(ReverseGeocodeRequest request) {
    log.info("Reverse geocoding coordinates: {}, {}", request.getLat(), request.getLng());
    String formattedAddress =
        identityVerificationService.reverseGeocode(request.getLat(), request.getLng());
    return ReverseGeocodeResponse.builder().formattedAddress(formattedAddress).build();
  }

  public AddressSuggestResponse suggestAddress(AddressSuggestRequest request) {
    log.info("Fetching address suggestions for input: {}", request.getInput());
    List<String> suggestions = identityVerificationService.suggestAddress(request.getInput());
    return AddressSuggestResponse.builder().suggestions(suggestions).build();
  }

  @Transactional
  public AddressSubmissionResponse submitAddress(AddressSubmissionRequest request) {
    String userId = getCurrentUserId();

    userRepository
        .findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    UserAddress userAddress =
        userAddressRepository.findByUserId(userId).orElseGet(UserAddress::new);

    // Block address changes while verification is in progress
    if (userAddress.getId() != null
        && userAddress.getAddressStatus() == AddressStatus.PENDING_VERIFICATION) {
      throw new RegistrationException(
          MSG_ADDRESS_VERIFICATION_PENDING, ADDRESS_VERIFICATION_PENDING);
    }

    userAddress.setUserId(userId);
    userAddress.setState(request.getState());
    userAddress.setLga(request.getLga());
    userAddress.setAddress(request.getAddress());
    userAddress.setLandmark(request.getLandmark());
    userAddress.setAddressStatus(AddressStatus.SUBMITTED);
    userAddress.setAddressVerified(false);
    userAddress.setDocumentType(null);
    userAddress.setFileName(null);
    userAddress.setFileUrl(null);

    userAddress = userAddressRepository.save(userAddress);

    log.info("Address submitted for user: {}", userId);
    return mapper.toAddressSubmissionResponse(userAddress);
  }

  @Transactional
  public AddressDocumentUploadResponse uploadAddressDocument(
      AddressDocumentUploadRequest request, MultipartFile file) {
    String userId = getCurrentUserId();

    UserAddress userAddress =
        userAddressRepository
            .findByUserId(userId)
            .orElseThrow(() -> new RegistrationException(MSG_ADDRESS_NOT_FOUND, ADDRESS_NOT_FOUND));

    InternalDocumentUploadResponse.UploadData uploadData =
        identityVerificationService.uploadDocument(file);

    // Persist document details to address record
    userAddress.setDocumentType(request.getDocumentType());
    userAddress.setFileName(uploadData.getFileName());
    userAddress.setFileUrl(uploadData.getFileUrl());
    userAddressRepository.save(userAddress);

    log.info(
        "Address document uploaded for user: {} - type: {}, fileName: {}",
        userId,
        request.getDocumentType(),
        uploadData.getFileName());

    return mapper.toDocumentUploadResponse(uploadData, request.getDocumentType());
  }

  @Transactional
  public String submitAddressDocument() {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    UserAddress userAddress =
        userAddressRepository
            .findByUserId(userId)
            .orElseThrow(() -> new RegistrationException(MSG_ADDRESS_NOT_FOUND, ADDRESS_NOT_FOUND));

    if (userAddress.getAddressStatus() == AddressStatus.PENDING_VERIFICATION) {
      throw new RegistrationException(
          MSG_ADDRESS_VERIFICATION_PENDING, ADDRESS_VERIFICATION_PENDING);
    }

    if (userAddress.getFileUrl() == null || userAddress.getDocumentType() == null) {
      throw new RegistrationException(MSG_DOCUMENT_NOT_UPLOADED, DOCUMENT_NOT_UPLOADED);
    }

    AddressDocumentType documentType = userAddress.getDocumentType();

    JsonNode verificationResult =
        identityVerificationService.verifyAddressDocument(userAddress.getFileUrl(), documentType);

    switch (documentType) {
      case ELECTRICITY_BILL, WASTE_BILL ->
          addressVerificationUtil.validateUtilityBillAddress(verificationResult, userAddress);
      case BANK_STATEMENT ->
          addressVerificationUtil.validateBusinessDocumentAddress(verificationResult, userAddress);
      case RENT_RECEIPT -> {
        String cacheKey = ADDRESS_VERIFICATION_CACHE_KEY_PREFIX + userId;
        cacheUtil.cacheObject(cacheKey, verificationResult, ADDRESS_VERIFICATION_CACHE_TTL_SECONDS);
      }
    }

    userAddress.setAddressStatus(AddressStatus.PENDING_VERIFICATION);
    userAddressRepository.save(userAddress);

    String accountNumber = resolveAccountNumber(user, userId);

    outboxService.publish(
        FundquestTopics.TIER_UPGRADE_REQUESTED,
        TierUpgradeRequestedEvent.builder()
            .userId(userId)
            .accountNumber(accountNumber)
            .targetTier("TIER_2")
            .addressDocumentType(documentType.name())
            .addressDocumentUrl(userAddress.getFileUrl())
            .state(userAddress.getState())
            .lga(userAddress.getLga())
            .address(userAddress.getAddress())
            .landmark(userAddress.getLandmark())
            .build());

    log.info("Tier 2 upgrade requested for userId={}", userId);

    return "Document submitted successfully. Pending verification.";
  }

  @Transactional
  public Tier3IdentityDocumentUploadResponse uploadTier3IdentityDocument(
      Tier3IdentityDocumentUploadRequest request, MultipartFile file) {

    String userId = getCurrentUserId();

    InternalDocumentUploadResponse.UploadData uploadData =
        identityVerificationService.uploadDocument(file);

    UserTier3Identity tier3Identity =
        tier3IdentityRepository.findByUserId(userId).orElseGet(UserTier3Identity::new);
    tier3Identity.setUserId(userId);
    tier3Identity.setIdentityType(request.getDocumentType());
    tier3Identity.setDocumentFileName(uploadData.getFileName());
    tier3Identity.setDocumentFileUrl(uploadData.getFileUrl());
    tier3IdentityRepository.save(tier3Identity);

    log.info(
        "Tier 3 identity document uploaded for user: {} - type: {}, fileName: {}",
        userId,
        request.getDocumentType(),
        uploadData.getFileName());

    return Tier3IdentityDocumentUploadResponse.builder()
        .fileName(uploadData.getFileName())
        .fileUrl(uploadData.getFileUrl())
        .contentType(uploadData.getContentType())
        .fileSizeBytes(uploadData.getFileSizeBytes())
        .documentType(request.getDocumentType())
        .message(MSG_TIER3_IDENTITY_DOCUMENT_UPLOADED)
        .build();
  }

  @Transactional
  public Tier3IdentitySubmitResponse submitTier3Identity(Tier3IdentitySubmitRequest request) {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    ProfileAccount account =
        userAccountResolver
            .findTierUpgradeAccount(userId)
            .filter(a -> a.tier() == AccountTier.TIER_2)
            .or(
                () -> {
                  userAccountResolver.evict(userId);
                  return userAccountResolver.findTierUpgradeAccount(userId);
                })
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_ACCOUNT_NOT_FOUND, ACCOUNT_NOT_FOUND));

    if (account.tier() != AccountTier.TIER_2) {
      throw new RegistrationException(MSG_TIER3_REQUIRES_TIER2, TIER3_REQUIRES_TIER2);
    }

    UserTier3Identity tier3Identity =
        tier3IdentityRepository
            .findByUserId(userId)
            .orElseThrow(
                () ->
                    new IdentityVerificationException(
                        MSG_TIER3_DOCUMENT_NOT_UPLOADED, TIER3_DOCUMENT_NOT_UPLOADED));

    if (!StringUtils.hasText(tier3Identity.getDocumentFileUrl())) {
      throw new IdentityVerificationException(
          MSG_TIER3_DOCUMENT_NOT_UPLOADED, TIER3_DOCUMENT_NOT_UPLOADED);
    }

    //    DocumentAnalyzeData analyzeData =
    //
    // identityVerificationService.analyzeIdentityDocument(tier3Identity.getDocumentFileUrl());

    //    if (!"VALID".equalsIgnoreCase(analyzeData.getReason())) {
    //      log.warn(
    //          "Tier 3 identity document analysis returned invalid reason: {} for user: {}",
    //          analyzeData.getReason(),
    //          userId);
    //      // Reset document fields so the user must re-upload a valid document
    //      tier3Identity.setDocumentFileName(null);
    //      tier3Identity.setDocumentFileUrl(null);
    //      tier3IdentityRepository.save(tier3Identity);
    //      throw new IdentityVerificationException(MSG_TIER3_DOCUMENT_INVALID,
    // TIER3_DOCUMENT_INVALID);
    //    }

    // tier3IdentityVerificationUtil.validateNameMatchesDocumentAnalysis(user, analyzeData);

    tier3Identity.setIsPolitician(request.getIsPolitician());
    tier3Identity.setIdentityType(request.getIdentityType());
    tier3Identity.setIdentityNumber(request.getIdentityNumber());
    tier3Identity.setDateOfIssuance(request.getDateOfIssuance());
    tier3Identity.setDateOfExpiry(request.getDateOfExpiry());
    tier3Identity.setDocumentCacheKey("analyzeData.getCacheKey()");
    tier3Identity.setTier3UpgradeStatus(AddressStatus.SUBMITTED);
    tier3IdentityRepository.save(tier3Identity);

    log.info("Tier 3 identity submitted successfully for user: {}", userId);

    return Tier3IdentitySubmitResponse.builder()
        .message(MSG_TIER3_IDENTITY_SUBMITTED)
        .cacheKey("analyzeData.getCacheKey()")
        .build();
  }

  @Transactional
  public NextOfKinSubmitResponse submitNextOfKin(NextOfKinSubmitRequest request) {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    // Ensure the identity verification step was completed before proceeding
    UserTier3Identity tier3Identity =
        tier3IdentityRepository
            .findByUserId(userId)
            .orElseThrow(
                () ->
                    new IdentityVerificationException(
                        MSG_TIER3_IDENTITY_NOT_COMPLETED, TIER3_IDENTITY_NOT_COMPLETED));

    if (!StringUtils.hasText(tier3Identity.getDocumentCacheKey())) {
      throw new IdentityVerificationException(
          MSG_TIER3_IDENTITY_NOT_COMPLETED, TIER3_IDENTITY_NOT_COMPLETED);
    }

    if (Boolean.TRUE.equals(tier3Identity.getUpgradePending())) {
      throw new RegistrationException(MSG_TIER3_UPGRADE_PENDING, TIER3_UPGRADE_PENDING);
    }

    UserNextOfKin nextOfKin =
        nextOfKinRepository.findByUserId(userId).orElseGet(UserNextOfKin::new);
    nextOfKin.setUserId(userId);
    nextOfKin.setFullName(request.getFullName());
    nextOfKin.setPhoneNumber(request.getPhoneNumber());
    nextOfKin.setRelationship(request.getRelationship());
    nextOfKin.setGender(request.getGender());
    nextOfKin.setAddress(request.getAddress());
    nextOfKin.setState(request.getState());
    nextOfKin.setLga(request.getLga());
    nextOfKin.setLandmark(request.getLandmark());
    nextOfKin.setEmail(request.getEmail());
    nextOfKin.setDateOfBirth(LocalDate.parse(request.getDateOfBirth()));
    nextOfKinRepository.save(nextOfKin);

    tier3Identity.setUpgradePending(true);
    tier3Identity.setTier3UpgradeStatus(AddressStatus.PENDING_VERIFICATION);
    tier3IdentityRepository.save(tier3Identity);

    UserAddress userAddress = userAddressRepository.findByUserId(userId).orElse(null);

    String accountNumber = resolveAccountNumber(user, userId);

    outboxService.publish(
        FundquestTopics.TIER_UPGRADE_REQUESTED,
        TierUpgradeRequestedEvent.builder()
            .userId(userId)
            .accountNumber(accountNumber)
            .targetTier("TIER_3")
            .identityDocumentType(
                tier3Identity.getIdentityType() != null
                    ? tier3Identity.getIdentityType().name()
                    : null)
            .identityDocumentUrl(tier3Identity.getDocumentFileUrl())
            .state(userAddress != null ? userAddress.getState() : null)
            .lga(userAddress != null ? userAddress.getLga() : null)
            .address(userAddress != null ? userAddress.getAddress() : null)
            .landmark(userAddress != null ? userAddress.getLandmark() : null)
            .build());

    log.info("Tier 3 upgrade requested for userId={}", userId);

    return NextOfKinSubmitResponse.builder().message(MSG_TIER3_NEXT_OF_KIN_SUBMITTED).build();
  }

  private TierUpgradeVerificationResponse processBvnVerification(String bvn, User user) {
    if (Boolean.TRUE.equals(user.getBvnVerified())) {
      throw new IdentityVerificationException(MSG_BVN_ALREADY_VERIFIED, BVN_ALREADY_VERIFIED);
    }

    IdentityVerificationResponse bvnResponse = identityVerificationService.verifyBvn(bvn);
    IdentityVerificationResponse.BvnDetails bvnData = bvnResponse.getData().getBvnData();

    validateIdentityMatchesUser(
        user,
        bvnData.getFirstName(),
        bvnData.getLastName(),
        bvnData.getMiddleName(),
        bvnData.getDateOfBirth() != null ? bvnData.getDateOfBirth().toString() : null,
        bvnData.getGender(),
        bvnData.getStateOfOrigin());

    user.setBvn(bvn);
    user.setBvnVerified(true);
    userRepository.save(user);

    log.info("BVN verified successfully for user: {}", user.getId());

    return TierUpgradeVerificationResponse.builder()
        .message("BVN verified successfully")
        .bvnVerified(true)
        .ninVerified(user.getNinVerified())
        .build();
  }

  private TierUpgradeVerificationResponse processNinVerification(String nin, User user) {
    if (Boolean.TRUE.equals(user.getNinVerified())) {
      throw new IdentityVerificationException(MSG_NIN_ALREADY_VERIFIED, NIN_ALREADY_VERIFIED);
    }

    IdentityVerificationResponse ninResponse = identityVerificationService.verifyNin(nin);
    IdentityVerificationResponse.NinDetails ninData = ninResponse.getData().getNinData();

    validateIdentityMatchesUser(
        user,
        ninData.getFirstName(),
        ninData.getLastName(),
        ninData.getMiddleName(),
        ninData.getDateOfBirth() != null ? ninData.getDateOfBirth().toString() : null,
        ninData.getGender(),
        ninData.getStateOfOrigin());

    user.setNin(nin);
    user.setNinVerified(true);
    userRepository.save(user);

    log.info("NIN verified successfully for user: {}", user.getId());

    return TierUpgradeVerificationResponse.builder()
        .message("NIN verified successfully")
        .bvnVerified(user.getBvnVerified())
        .ninVerified(true)
        .build();
  }

  private void validateIdentityMatchesUser(
      User user,
      String firstName,
      String lastName,
      String middleName,
      String dateOfBirth,
      String gender,
      String stateOfOrigin) {

    boolean matches = true;

    if (user.getFirstName() != null && !user.getFirstName().equalsIgnoreCase(firstName)) {
      matches = false;
    }
    if (user.getLastName() != null && !user.getLastName().equalsIgnoreCase(lastName)) {
      matches = false;
    }
    if (user.getMiddleName() != null
        && middleName != null
        && !user.getMiddleName().equalsIgnoreCase(middleName)) {
      matches = false;
    }
    if (user.getDateOfBirth() != null
        && dateOfBirth != null
        && !user.getDateOfBirth().toString().equals(dateOfBirth)) {
      matches = false;
    }
    if (user.getGender() != null
        && gender != null
        && !user.getGender().name().equalsIgnoreCase(gender)) {
      matches = false;
    }
    if (user.getStateOfOrigin() != null && stateOfOrigin != null) {
      String userState = user.getStateOfOrigin().toLowerCase();
      String apiState = stateOfOrigin.toLowerCase();
      if (!userState.contains(apiState) && !apiState.contains(userState)) {
        matches = false;
      }
    }

    if (!matches) {
      log.warn("Identity verification mismatch for user: {}", user.getId());
      throw new IdentityVerificationException(
          MSG_IDENTITY_VERIFICATION_MISMATCH, IDENTITY_VERIFICATION_MISMATCH);
    }
  }

  @Transactional
  public void recordIdentityConsent(TierUpgradeIdentityConsentRequest request) {
    String userId = getCurrentUserId();
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    if (Boolean.TRUE.equals(request.getBvnConsent())) {
      user.setBvnConsentGranted(true);
    } else {
      user.setNinConsentGranted(true);
    }
    userRepository.save(user);
  }

  private String resolveAccountNumber(User user, String userId) {
    return userAccountResolver
        .findTierUpgradeAccount(userId)
        .map(ProfileAccount::accountNumber)
        .orElse(null);
  }
}

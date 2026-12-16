package com.fundquest.digitalbanking.usermanagement.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fasterxml.jackson.databind.JsonNode;
import com.fundquest.digitalbanking.exception.RegistrationException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.identityverification.dto.response.InternalDocumentUploadResponse;
import com.fundquest.digitalbanking.identityverification.service.IdentityVerificationService;
import com.fundquest.digitalbanking.kafka.ContactChangeTopics;
import com.fundquest.digitalbanking.kafka.dto.AddressChangeRequestedEvent;
import com.fundquest.digitalbanking.kafka.outbox.OutboxService;
import com.fundquest.digitalbanking.models.entity.UserAddress;
import com.fundquest.digitalbanking.models.enumeration.AddressDocumentType;
import com.fundquest.digitalbanking.models.enumeration.AddressStatus;
import com.fundquest.digitalbanking.models.enumeration.ContactChangeType;
import com.fundquest.digitalbanking.repository.UserAddressRepository;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.usermanagement.dto.request.ApplyAddressChangeRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ChangeAddressDocumentRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.ChangeAddressRequest;
import com.fundquest.digitalbanking.usermanagement.util.AddressVerificationUtil;
import com.fundquest.digitalbanking.util.RedisCacheUtil;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Address update flow, independent of tier upgrade. The customer's current address is left
 * untouched until backoffice approves the request and calls {@link #applyApprovedAddressChange}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AddressChangeService {

  private final UserRepository userRepository;
  private final UserAddressRepository userAddressRepository;
  private final IdentityVerificationService identityVerificationService;
  private final AddressVerificationUtil addressVerificationUtil;
  private final OutboxService outboxService;
  private final RedisCacheUtil cacheUtil;
  private final ContactChangeRequestService contactChangeRequestService;

  /** Step 1: validate and hold the proposed address until its document is submitted. */
  public void submitAddress(ChangeAddressRequest request) {
    String userId = getCurrentUserId();

    userRepository
        .findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    contactChangeRequestService.assertNoPending(userId, ContactChangeType.ADDRESS);

    UserAddress current = userAddressRepository.findByUserId(userId).orElse(null);
    if (current != null && current.getAddressStatus() == AddressStatus.PENDING_VERIFICATION) {
      throw new RegistrationException(
          MSG_ADDRESS_VERIFICATION_PENDING, ADDRESS_VERIFICATION_PENDING);
    }

    cacheUtil.cacheObject(
        CHANGE_ADDRESS_PENDING_PREFIX + userId, request, CHANGE_ADDRESS_PENDING_TTL_SECONDS);
    log.info("Change address proposal held for userId={}", userId);
  }

  /** Step 2: upload + verify the document against the held address, then publish the event. */
  @Transactional
  public String submitAddressDocument(ChangeAddressDocumentRequest docRequest) {
    String userId = getCurrentUserId();
    String cacheKey = CHANGE_ADDRESS_PENDING_PREFIX + userId;

    ChangeAddressRequest request = cacheUtil.getCachedObject(cacheKey, ChangeAddressRequest.class);
    if (request == null) {
      throw new RegistrationException(MSG_ADDRESS_NOT_FOUND, ADDRESS_NOT_FOUND);
    }

    UserAddress current = userAddressRepository.findByUserId(userId).orElse(null);

    if (current != null && current.getAddressStatus() == AddressStatus.PENDING_VERIFICATION) {
      throw new RegistrationException(
          MSG_ADDRESS_VERIFICATION_PENDING, ADDRESS_VERIFICATION_PENDING);
    }

    InternalDocumentUploadResponse.UploadData uploadData =
        identityVerificationService.uploadDocument(docRequest.getFile());

    // Transient (never persisted) holder so the existing validators can be reused
    UserAddress proposed = new UserAddress();
    proposed.setUserId(userId);
    proposed.setState(request.getState());
    proposed.setLga(request.getLga());
    proposed.setAddress(request.getAddress());
    proposed.setLandmark(request.getLandmark());

    AddressDocumentType documentType = docRequest.getDocumentType();
    JsonNode verificationResult =
        identityVerificationService.verifyAddressDocument(uploadData.getFileUrl(), documentType);

    switch (documentType) {
      case ELECTRICITY_BILL, WASTE_BILL ->
          addressVerificationUtil.validateUtilityBillAddress(verificationResult, proposed);
      case BANK_STATEMENT ->
          addressVerificationUtil.validateBusinessDocumentAddress(verificationResult, proposed);
      case RENT_RECEIPT -> {
        // No automated match; backoffice reviews the document manually
      }
    }

    String requestId =
        contactChangeRequestService.createPending(
            userId,
            ContactChangeType.ADDRESS,
            String.join(", ", request.getAddress(), request.getLga(), request.getState()));

    outboxService.publish(
        ContactChangeTopics.ADDRESS_CHANGE_REQUESTED,
        AddressChangeRequestedEvent.builder()
            .requestId(requestId)
            .userId(userId)
            .currentState(current != null ? current.getState() : null)
            .currentLga(current != null ? current.getLga() : null)
            .currentAddress(current != null ? current.getAddress() : null)
            .currentLandmark(current != null ? current.getLandmark() : null)
            .newState(request.getState())
            .newLga(request.getLga())
            .newAddress(request.getAddress())
            .newLandmark(request.getLandmark())
            .documentType(documentType.name())
            .documentUrl(uploadData.getFileUrl())
            .documentFileName(uploadData.getFileName())
            .requestedAt(Instant.now().toString())
            .build());

    cacheUtil.deleteKey(cacheKey);

    log.info("Address change request published for userId={}", userId);
    return MSG_CHANGE_ADDRESS_SUBMITTED;
  }

  @Transactional
  public void applyApprovedAddressChange(String userId, ApplyAddressChangeRequest request) {
    userRepository
        .findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    UserAddress address = userAddressRepository.findByUserId(userId).orElseGet(UserAddress::new);
    address.setUserId(userId);
    address.setState(request.getState());
    address.setLga(request.getLga());
    address.setAddress(request.getAddress());
    address.setLandmark(request.getLandmark());
    address.setDocumentType(request.getDocumentType());
    address.setFileUrl(request.getDocumentUrl());
    address.setFileName(request.getDocumentFileName());
    address.setAddressStatus(AddressStatus.VERIFIED);
    address.setAddressVerified(true);
    userAddressRepository.save(address);

    contactChangeRequestService.markApproved(userId, ContactChangeType.ADDRESS);
    log.info("Approved address change applied for userId={}", userId);
  }
}

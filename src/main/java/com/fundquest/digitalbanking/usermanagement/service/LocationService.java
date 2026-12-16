package com.fundquest.digitalbanking.usermanagement.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.identityverification.service.IdentityVerificationService;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.entity.UserLocationHistory;
import com.fundquest.digitalbanking.repository.UserLocationHistoryRepository;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.usermanagement.dto.request.LocationCaptureRequest;
import com.fundquest.digitalbanking.usermanagement.dto.request.LocationConsentRequest;
import com.fundquest.digitalbanking.usermanagement.dto.response.LocationCaptureResponse;
import com.fundquest.digitalbanking.usermanagement.dto.response.LocationConsentResponse;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationService {

  private final UserRepository userRepository;
  private final UserLocationHistoryRepository locationHistoryRepository;
  private final IdentityVerificationService identityVerificationService;

  @Transactional
  public LocationConsentResponse updateConsent(LocationConsentRequest request) {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    user.setLocationConsentGranted(request.getGranted());
    userRepository.save(user);

    log.info(
        "Location consent {} for userId={}", request.getGranted() ? "granted" : "revoked", userId);

    return LocationConsentResponse.builder()
        .locationConsentGranted(user.getLocationConsentGranted())
        .build();
  }

  @Transactional
  public LocationCaptureResponse captureLocation(LocationCaptureRequest request) {
    String userId = getCurrentUserId();

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    if (!Boolean.TRUE.equals(user.getLocationConsentGranted())) {
      throw new BadRequestException(MSG_LOCATION_CONSENT_NOT_GRANTED, LOCATION_CONSENT_NOT_GRANTED);
    }

    String formattedAddress = null;
    try {
      formattedAddress =
          identityVerificationService.reverseGeocode(request.getLatitude(), request.getLongitude());
    } catch (Exception e) {
      log.warn(
          "Reverse geocode failed for userId={}, coords=[{},{}]: {}",
          userId,
          request.getLatitude(),
          request.getLongitude(),
          e.getMessage());
    }

    UserLocationHistory history = new UserLocationHistory();
    history.setUserId(userId);
    history.setLatitude(new BigDecimal(request.getLatitude()));
    history.setLongitude(new BigDecimal(request.getLongitude()));
    history.setFormattedAddress(formattedAddress);
    locationHistoryRepository.save(history);

    log.info("Location captured for userId={}, address={}", userId, formattedAddress);

    return LocationCaptureResponse.builder()
        .locationId(history.getId())
        .formattedAddress(formattedAddress)
        .capturedAt(history.getCreatedAt())
        .build();
  }
}

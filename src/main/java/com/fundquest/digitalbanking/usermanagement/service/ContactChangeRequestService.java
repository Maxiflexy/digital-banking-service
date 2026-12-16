package com.fundquest.digitalbanking.usermanagement.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.MSG_CHANGE_REQUEST_PENDING;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.CHANGE_REQUEST_PENDING;

import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.models.entity.ContactChangeRequest;
import com.fundquest.digitalbanking.models.enumeration.ContactChangeStatus;
import com.fundquest.digitalbanking.models.enumeration.ContactChangeType;
import com.fundquest.digitalbanking.repository.ContactChangeRequestRepository;
import com.github.f4b6a3.ulid.UlidCreator;
import java.time.OffsetDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Tracks phone/email/address change requests so a user can't have two pending at once. */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContactChangeRequestService {

  private final ContactChangeRequestRepository repository;

  @Transactional(readOnly = true)
  public void assertNoPending(String userId, ContactChangeType type) {
    if (repository.existsByUserIdAndChangeTypeAndStatus(
        userId, type, ContactChangeStatus.PENDING)) {
      throw new BadRequestException(
          String.format(MSG_CHANGE_REQUEST_PENDING, type.name().toLowerCase()),
          CHANGE_REQUEST_PENDING);
    }
  }

  @Transactional(readOnly = true)
  public Map<ContactChangeType, ContactChangeRequest> getLatestByType(String userId) {
    Map<ContactChangeType, ContactChangeRequest> latest = new EnumMap<>(ContactChangeType.class);
    List<ContactChangeRequest> requests = repository.findByUserIdOrderByCreatedAtDesc(userId);
    for (ContactChangeRequest r : requests) {
      latest.putIfAbsent(r.getChangeType(), r);
    }
    return latest;
  }

  /** Records a new PENDING request and returns its id (used as the event requestId). */
  @Transactional
  public String createPending(String userId, ContactChangeType type, String newValue) {
    assertNoPending(userId, type);

    ContactChangeRequest request = new ContactChangeRequest();
    request.setId(UlidCreator.getMonotonicUlid().toString());
    request.setUserId(userId);
    request.setChangeType(type);
    request.setStatus(ContactChangeStatus.PENDING);
    request.setNewValue(newValue);
    repository.save(request);
    return request.getId();
  }

  /** Called when backoffice applies an approved change through the internal endpoints. */
  @Transactional
  public void markApproved(String userId, ContactChangeType type) {
    repository
        .findFirstByUserIdAndChangeTypeAndStatus(userId, type, ContactChangeStatus.PENDING)
        .ifPresent(r -> complete(r, ContactChangeStatus.APPROVED, null, null));
  }

  /** Applies a backoffice decision received on the completed topic. Idempotent. */
  @Transactional
  public void completeFromEvent(
      String requestId,
      String userId,
      ContactChangeType type,
      boolean approved,
      String note,
      String approverId) {
    Optional<ContactChangeRequest> found =
        requestId != null ? repository.findById(requestId) : Optional.empty();

    if (found.isEmpty() && userId != null && type != null) {
      found =
          repository.findFirstByUserIdAndChangeTypeAndStatus(
              userId, type, ContactChangeStatus.PENDING);
    }

    if (found.isEmpty()) {
      log.warn("No change request found: requestId={} userId={} type={}", requestId, userId, type);
      return;
    }
    ContactChangeRequest request = found.get();
    if (request.getStatus() != ContactChangeStatus.PENDING) {
      log.info(
          "Change request {} already {}; ignoring completion",
          request.getId(),
          request.getStatus());
      return;
    }
    complete(
        request,
        approved ? ContactChangeStatus.APPROVED : ContactChangeStatus.DECLINED,
        note,
        approverId);
  }

  private void complete(
      ContactChangeRequest request, ContactChangeStatus status, String note, String approverId) {
    request.setStatus(status);
    request.setDeclineNote(note);
    request.setApproverId(approverId);
    request.setCompletedAt(OffsetDateTime.now());
    repository.save(request);
    log.info(
        "Change request {} ({}) for userId={} marked {}",
        request.getId(),
        request.getChangeType(),
        request.getUserId(),
        status);
  }
}

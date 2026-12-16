package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.ContactChangeRequest;
import com.fundquest.digitalbanking.models.enumeration.ContactChangeStatus;
import com.fundquest.digitalbanking.models.enumeration.ContactChangeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContactChangeRequestRepository
    extends JpaRepository<ContactChangeRequest, String> {

  boolean existsByUserIdAndChangeTypeAndStatus(
      String userId, ContactChangeType changeType, ContactChangeStatus status);

  List<ContactChangeRequest> findByUserIdOrderByCreatedAtDesc(String userId);

  Optional<ContactChangeRequest> findFirstByUserIdAndChangeTypeAndStatus(
      String userId, ContactChangeType changeType, ContactChangeStatus status);
}

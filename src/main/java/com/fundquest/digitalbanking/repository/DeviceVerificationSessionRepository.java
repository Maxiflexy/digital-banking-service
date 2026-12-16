package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.DeviceVerificationSession;
import com.fundquest.digitalbanking.models.enumeration.DeviceVerificationStatus;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DeviceVerificationSessionRepository
    extends JpaRepository<DeviceVerificationSession, String> {

  Optional<DeviceVerificationSession> findBySessionReference(String sessionReference);

  @Modifying
  @Query(
      "UPDATE DeviceVerificationSession s SET s.status = :status WHERE s.expiresAt < :now AND s.status != 'VERIFIED'")
  void markExpiredSessions(
      @Param("status") DeviceVerificationStatus status, @Param("now") OffsetDateTime now);
}

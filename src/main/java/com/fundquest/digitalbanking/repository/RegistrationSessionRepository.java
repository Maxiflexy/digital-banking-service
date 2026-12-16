package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.RegistrationSession;
import com.fundquest.digitalbanking.models.enumeration.SessionStatus;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RegistrationSessionRepository extends JpaRepository<RegistrationSession, String> {

  Optional<RegistrationSession> findBySessionReference(String sessionReference);

  Optional<RegistrationSession> findByPhoneNumberAndStatus(
      String phoneNumber, SessionStatus status);

  @Query(
      "SELECT s FROM RegistrationSession s "
          + "WHERE s.phoneNumber = :phoneNumber "
          + "ORDER BY s.createdAt DESC "
          + "LIMIT 1")
  Optional<RegistrationSession> findMostRecentByPhoneNumber(
      @Param("phoneNumber") String phoneNumber);

  @Query(
      "SELECT s FROM RegistrationSession s "
          + "WHERE s.status = 'IN_PROGRESS' "
          + "AND s.expiresAt < :now")
  List<RegistrationSession> findExpiredInProgressSessions(@Param("now") OffsetDateTime now);

  @Modifying
  @Query(
      "UPDATE RegistrationSession s "
          + "SET s.status = 'EXPIRED' "
          + "WHERE s.status = 'IN_PROGRESS' "
          + "AND s.expiresAt < :cutoffTime")
  int markExpiredSessions(@Param("cutoffTime") OffsetDateTime cutoffTime);

  @Query(
      "SELECT COUNT(s) FROM RegistrationSession s "
          + "WHERE s.phoneNumber = :phoneNumber "
          + "AND s.status = 'IN_PROGRESS'")
  long countActiveSessionsByPhoneNumber(@Param("phoneNumber") String phoneNumber);

  Optional<RegistrationSession> findFirstByUserIdAndAccountPurposeIsNotNullOrderByCreatedAtDesc(
      String userId);

  boolean existsByPhoneNumberAndStatus(String phoneNumber, SessionStatus status);
}

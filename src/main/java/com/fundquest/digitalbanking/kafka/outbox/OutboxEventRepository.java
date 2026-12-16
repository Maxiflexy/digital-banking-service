package com.fundquest.digitalbanking.kafka.outbox;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, String> {

  /**
   * Due events, oldest first. An event is held back while an older unsent event with the same key
   * exists, so events for one key are never sent out of order. SKIP LOCKED lets several instances
   * share the work without picking the same rows.
   */
  @Query(
      value =
          """
          SELECT o.* FROM outbox_event o
          WHERE o.status = 'NEW' AND o.deleted = FALSE AND o.next_attempt_at <= NOW()
            AND NOT EXISTS (
              SELECT 1 FROM outbox_event e
              WHERE e.event_key = o.event_key AND e.status = 'NEW' AND e.deleted = FALSE
                AND (e.created_at, e.id) < (o.created_at, o.id))
          ORDER BY o.created_at, o.id
          LIMIT :limit
          FOR UPDATE SKIP LOCKED
          """,
      nativeQuery = true)
  List<OutboxEvent> lockDue(@Param("limit") int limit);

  @Modifying
  @Query(
      value = "DELETE FROM outbox_event WHERE status = 'SENT' AND sent_at < :cutoff",
      nativeQuery = true)
  int deleteSentBefore(@Param("cutoff") OffsetDateTime cutoff);

  long countByStatus(OutboxEventStatus status);
}

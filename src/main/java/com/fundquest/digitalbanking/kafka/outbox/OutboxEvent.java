package com.fundquest.digitalbanking.kafka.outbox;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

/** An event waiting to be published, written in the same transaction as the change it reports. */
@Entity
@Table(name = "outbox_event")
@Getter
@Setter
@SQLRestriction("deleted = false")
public class OutboxEvent extends BaseEntity {

  @Column(name = "topic", nullable = false, length = 200)
  private String topic;

  @Column(name = "event_key", length = 200)
  private String eventKey;

  /** The event as JSON, serialised the same way the Kafka lib would have. */
  @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
  private String payload;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  private OutboxEventStatus status = OutboxEventStatus.NEW;

  @Column(name = "attempts", nullable = false)
  private int attempts;

  @Column(name = "next_attempt_at", nullable = false)
  private OffsetDateTime nextAttemptAt = OffsetDateTime.now();

  @Column(name = "last_error", length = 1000)
  private String lastError;

  @Column(name = "sent_at")
  private OffsetDateTime sentAt;
}

package com.fundquest.digitalbanking.kafka.outbox;

public enum OutboxEventStatus {
  /** Waiting to be sent, or being retried. */
  NEW,
  /** Acknowledged by the broker. */
  SENT,
  /** Can never be sent (unreadable payload). Needs manual attention. */
  DEAD
}

package com.fundquest.digitalbanking.kafka.outbox;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fundquest.kafka.publisher.KafkaPublisher;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Sends outbox events to Kafka. An event is only marked SENT once the broker acknowledges it; any
 * failure leaves it NEW to be retried with a growing delay, so a broker outage delays events
 * instead of losing them.
 */
@Slf4j
@Component
public class OutboxRelay {

  private static final long SEND_TIMEOUT_SECONDS = 10;
  private static final long MAX_BACKOFF_SECONDS = 300;
  private static final int ALERT_AFTER_ATTEMPTS = 10;
  private static final int SENT_RETENTION_DAYS = 7;

  private final OutboxEventRepository repository;
  private final KafkaPublisher kafkaPublisher;
  private final TransactionTemplate tx;
  private final ObjectReader reader;
  private final int batchSize;

  public OutboxRelay(
      OutboxEventRepository repository,
      KafkaPublisher kafkaPublisher,
      PlatformTransactionManager transactionManager,
      @Value("${fundquest.outbox.batch-size:50}") int batchSize) {
    this.repository = repository;
    this.kafkaPublisher = kafkaPublisher;
    this.tx = new TransactionTemplate(transactionManager);
    this.batchSize = batchSize;
    this.reader =
        OutboxService.MAPPER
            .readerFor(JsonNode.class)
            .with(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
  }

  @Scheduled(fixedDelayString = "${fundquest.outbox.relay-delay-ms:1000}")
  public void relay() {
    try {
      tx.executeWithoutResult(status -> sendBatch(repository.lockDue(batchSize)));
    } catch (RuntimeException e) {
      log.error("Outbox relay run failed", e);
    }
  }

  @Scheduled(cron = "${fundquest.outbox.cleanup-cron:0 30 3 * * *}")
  public void cleanup() {
    Integer removed =
        tx.execute(
            status ->
                repository.deleteSentBefore(OffsetDateTime.now().minusDays(SENT_RETENTION_DAYS)));
    log.info("Outbox cleanup removed {} sent events", removed == null ? 0 : removed);
  }

  private void sendBatch(List<OutboxEvent> events) {
    for (OutboxEvent event : events) {
      JsonNode payload;
      try {
        payload = reader.readValue(event.getPayload());
      } catch (Exception e) {
        event.setStatus(OutboxEventStatus.DEAD);
        event.setLastError(truncate("Unreadable payload: " + e.getMessage()));
        log.error("Outbox event {} on {} can never be sent", event.getId(), event.getTopic(), e);
        continue;
      }
      try {
        kafkaPublisher
            .publishAsync(event.getTopic(), event.getEventKey(), payload)
            .get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        event.setStatus(OutboxEventStatus.SENT);
        event.setSentAt(OffsetDateTime.now());
        event.setLastError(null);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return;
      } catch (ExecutionException | TimeoutException | RuntimeException e) {
        recordFailure(event, e);
        return;
      }
    }
  }

  private void recordFailure(OutboxEvent event, Exception error) {
    int attempts = event.getAttempts() + 1;
    event.setAttempts(attempts);
    event.setNextAttemptAt(
        OffsetDateTime.now()
            .plusSeconds(Math.min(MAX_BACKOFF_SECONDS, 1L << Math.min(attempts, 9))));
    event.setLastError(truncate(String.valueOf(error.getMessage())));
    if (attempts >= ALERT_AFTER_ATTEMPTS) {
      log.error(
          "Outbox event {} on {} still unsent after {} attempts",
          event.getId(),
          event.getTopic(),
          attempts,
          error);
    } else {
      log.warn(
          "Outbox event {} on {} not sent (attempt {}): {}",
          event.getId(),
          event.getTopic(),
          attempts,
          error.getMessage());
    }
  }

  private static String truncate(String value) {
    return value.length() > 1000 ? value.substring(0, 1000) : value;
  }
}

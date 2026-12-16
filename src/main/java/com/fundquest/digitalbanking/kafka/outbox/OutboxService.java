package com.fundquest.digitalbanking.kafka.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.support.JacksonUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Replaces direct Kafka publishing. The event is saved with the caller's transaction, so it exists
 * if and only if the business change was committed; {@link OutboxRelay} sends it afterwards and
 * retries until the broker acknowledges it. Delivery is at-least-once, so consumers must tolerate
 * duplicates.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxService {

  static final ObjectMapper MAPPER = JacksonUtils.enhancedObjectMapper();

  private final OutboxEventRepository repository;

  @Transactional
  public void publish(String topic, Object payload) {
    publish(topic, null, payload);
  }

  @Transactional
  public void publish(String topic, String key, Object payload) {
    OutboxEvent event = new OutboxEvent();
    event.setTopic(topic);
    event.setEventKey(key);
    try {
      event.setPayload(MAPPER.writeValueAsString(payload));
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Cannot serialise event for topic " + topic, e);
    }
    repository.save(event);
  }
}

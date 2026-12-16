package com.fundquest.digitalbanking.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fundquest.digitalbanking.kafka.dto.ContactChangeCompletedEvent;
import com.fundquest.digitalbanking.models.enumeration.ContactChangeType;
import com.fundquest.digitalbanking.usermanagement.service.ContactChangeRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ContactChangeCompletedConsumer {

  private final ObjectMapper objectMapper;
  private final ContactChangeRequestService contactChangeRequestService;

  @KafkaListener(
      topics = ContactChangeTopics.CONTACT_CHANGE_COMPLETED,
      groupId = "${spring.application.name}")
  public void onContactChangeCompleted(ConsumerRecord<String, String> record) {
    try {
      ContactChangeCompletedEvent event =
          objectMapper.readValue(record.value(), ContactChangeCompletedEvent.class);
      log.info(
          "Contact change completed: requestId={} userId={} type={} approved={}",
          event.getRequestId(),
          event.getUserId(),
          event.getChangeType(),
          event.isApproved());

      ContactChangeType type;
      try {
        type = ContactChangeType.valueOf(event.getChangeType());
      } catch (IllegalArgumentException | NullPointerException e) {
        log.warn(
            "Unknown changeType '{}' on requestId={}", event.getChangeType(), event.getRequestId());
        return;
      }

      contactChangeRequestService.completeFromEvent(
          event.getRequestId(),
          event.getUserId(),
          type,
          event.isApproved(),
          event.getNote(),
          event.getApproverId());

      if (!event.isApproved()) {
        // TODO: trigger push notification — "Your <type> change was declined: <note>"
        log.info("{} change declined for userId={}: {}", type, event.getUserId(), event.getNote());
      }
    } catch (JsonProcessingException e) {
      log.error("Failed to parse ContactChangeCompletedEvent: {}", e.getMessage());
    }
  }
}

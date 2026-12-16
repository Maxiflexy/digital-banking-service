package com.fundquest.digitalbanking.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fundquest.digitalbanking.account.service.GoalVestProtectionService;
import com.fundquest.digitalbanking.account.service.UserAccountResolver;
import com.fundquest.digitalbanking.kafka.dto.AccountProtectionUpdateCompletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountProtectionUpdateCompletedConsumer {

  private final ObjectMapper objectMapper;
  private final GoalVestProtectionService goalVestProtectionService;
  private final UserAccountResolver userAccountResolver;

  @KafkaListener(
      topics = AccountClosureTopics.ACCOUNT_PROTECTION_UPDATE_COMPLETED,
      groupId = "${spring.application.name}-account-protection-update-completed")
  public void onProtectionUpdateCompleted(ConsumerRecord<String, String> record) {
    AccountProtectionUpdateCompletedEvent event;
    try {
      event = objectMapper.readValue(record.value(), AccountProtectionUpdateCompletedEvent.class);
    } catch (JsonProcessingException e) {
      log.error(
          "Failed to parse AccountProtectionUpdateCompletedEvent: topic={} partition={} offset={}",
          record.topic(),
          record.partition(),
          record.offset());
      return;
    }

    log.info(
        "Account protection update completed: userId={} accountNumber={} success={}",
        event.getUserId(),
        event.getAccountNumber(),
        event.isSuccess());

    goalVestProtectionService.completeUpdate(event);
    userAccountResolver.evict(event.getUserId());
  }
}

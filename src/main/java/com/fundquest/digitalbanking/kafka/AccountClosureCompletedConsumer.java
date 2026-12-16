package com.fundquest.digitalbanking.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fundquest.digitalbanking.account.service.AccountClosureService;
import com.fundquest.digitalbanking.account.service.UserAccountResolver;
import com.fundquest.digitalbanking.kafka.dto.AccountClosureCompletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountClosureCompletedConsumer {

  private final ObjectMapper objectMapper;
  private final UserAccountResolver userAccountResolver;
  private final AccountClosureService accountClosureService;

  @KafkaListener(
      topics = AccountClosureTopics.ACCOUNT_CLOSURE_COMPLETED,
      groupId = "${spring.application.name}-account-closure-completed")
  public void onAccountClosureCompleted(ConsumerRecord<String, String> record) {
    AccountClosureCompletedEvent event;
    try {
      event = objectMapper.readValue(record.value(), AccountClosureCompletedEvent.class);
    } catch (JsonProcessingException e) {
      log.error(
          "Failed to parse AccountClosureCompletedEvent: topic={} partition={} offset={}",
          record.topic(),
          record.partition(),
          record.offset());
      return;
    }

    log.info(
        "Account closure completed: userId={} accountNumber={} approved={}",
        event.getUserId(),
        event.getAccountNumber(),
        event.isApproved());

    accountClosureService.completeClosure(
        event.getAccountNumber(), event.isApproved(), event.getNote());
    userAccountResolver.evict(event.getUserId());
  }
}

package com.fundquest.digitalbanking.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fundquest.digitalbanking.account.service.UserAccountResolver;
import com.fundquest.digitalbanking.kafka.dto.TierUpgradeCompletedEvent;
import com.fundquest.digitalbanking.models.entity.UserAddress;
import com.fundquest.digitalbanking.models.entity.UserTier3Identity;
import com.fundquest.digitalbanking.models.enumeration.AddressStatus;
import com.fundquest.digitalbanking.repository.UserAddressRepository;
import com.fundquest.digitalbanking.repository.UserTier3IdentityRepository;
import com.fundquest.kafka.topic.FundquestTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class TierUpgradeCompletedConsumer {

  private final ObjectMapper objectMapper;
  private final UserAccountResolver userAccountResolver;
  private final UserAddressRepository userAddressRepository;
  private final UserTier3IdentityRepository tier3IdentityRepository;

  @KafkaListener(
      topics = FundquestTopics.TIER_UPGRADE_COMPLETED,
      groupId = "${spring.application.name}")
  @Transactional
  public void onTierUpgradeCompleted(ConsumerRecord<String, String> record) {
    try {
      TierUpgradeCompletedEvent event =
          objectMapper.readValue(record.value(), TierUpgradeCompletedEvent.class);
      log.info(
          "Tier upgrade completed: userId={} newTier={} approved={}",
          event.getUserId(),
          event.getNewTier(),
          event.isApproved());

      if (!event.isApproved()) {
        handleRejection(event);
        return;
      }

      handleApproval(event);

    } catch (JsonProcessingException e) {
      log.error("Failed to parse TierUpgradeCompletedEvent: {}", e.getMessage());
    }
  }

  private void handleApproval(TierUpgradeCompletedEvent event) {
    userAccountResolver.evict(event.getUserId());

    if ("TIER_2".equals(event.getNewTier())) {
      UserAddress address = userAddressRepository.findByUserId(event.getUserId()).orElse(null);
      if (address != null) {
        address.setAddressStatus(AddressStatus.VERIFIED);
        address.setAddressVerified(true);
        userAddressRepository.save(address);
        log.info("Address verified for userId={}", event.getUserId());
      }
    }

    if ("TIER_3".equals(event.getNewTier())) {
      UserTier3Identity tier3Identity =
          tier3IdentityRepository.findByUserId(event.getUserId()).orElse(null);
      if (tier3Identity != null) {
        tier3Identity.setTier3UpgradeStatus(AddressStatus.VERIFIED);
        tier3Identity.setUpgradePending(false);
        tier3IdentityRepository.save(tier3Identity);
        log.info("Tier 3 identity verified for userId={}", event.getUserId());
      }
    }

    // TODO: trigger push notification — "Your account has been upgraded to <newTier>"
  }

  private void handleRejection(TierUpgradeCompletedEvent event) {
    if ("TIER_2".equals(event.getNewTier())) {
      UserAddress address = userAddressRepository.findByUserId(event.getUserId()).orElse(null);
      if (address != null) {
        address.setAddressStatus(AddressStatus.FAILED);
        userAddressRepository.save(address);
        log.info("Address marked FAILED for userId={}", event.getUserId());
      }
    }

    if ("TIER_3".equals(event.getNewTier())) {
      UserTier3Identity tier3Identity =
          tier3IdentityRepository.findByUserId(event.getUserId()).orElse(null);
      if (tier3Identity != null) {
        tier3Identity.setTier3UpgradeStatus(AddressStatus.FAILED);
        tier3Identity.setUpgradePending(false);
        tier3IdentityRepository.save(tier3Identity);
        log.info("Tier 3 upgrade marked FAILED for userId={}", event.getUserId());
      }
    }

    log.info(
        "Tier upgrade to {} rejected for userId={}: {}",
        event.getNewTier(),
        event.getUserId(),
        event.getNote());
    // TODO: trigger push notification — "Your tier upgrade was rejected: <note>"
  }
}

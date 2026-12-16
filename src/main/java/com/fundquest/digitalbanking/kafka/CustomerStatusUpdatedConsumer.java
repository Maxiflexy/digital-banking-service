package com.fundquest.digitalbanking.kafka;

import com.fundquest.digitalbanking.kafka.dto.CustomerStatusUpdatedEvent;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.enumeration.UserStatus;
import com.fundquest.digitalbanking.onboarding.service.BiometricService;
import com.fundquest.digitalbanking.repository.UserRepository;
import com.fundquest.digitalbanking.security.ActiveSessionManager;
import com.fundquest.kafka.topic.FundquestTopics;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerStatusUpdatedConsumer {

  private final UserRepository userRepository;
  private final ActiveSessionManager activeSessionManager;
  private final BiometricService biometricService;

  @KafkaListener(
      topics = FundquestTopics.CUSTOMER_STATUS_UPDATED,
      groupId = "${spring.application.name}")
  @Transactional
  public void onCustomerStatusUpdated(CustomerStatusUpdatedEvent event) {
    log.info(
        "Consuming CustomerStatusUpdatedEvent: userId={} status={}",
        event.getUserId(),
        event.getStatus());

    if (!StringUtils.hasText(event.getUserId()) || !StringUtils.hasText(event.getStatus())) {
      log.warn("Skipping customer status event — missing userId or status");
      return;
    }

    Optional<UserStatus> target = toUserStatus(event.getStatus());
    if (target.isEmpty()) {
      log.warn(
          "Ignoring unsupported backoffice status {} for userId={}",
          event.getStatus(),
          event.getUserId());
      return;
    }

    Optional<User> found = userRepository.findById(event.getUserId());
    if (found.isEmpty()) {
      log.warn("No mobile user found for userId={}, skipping status update", event.getUserId());
      return;
    }

    User user = found.get();
    if (user.getStatus() == target.get()) {
      log.info("User {} already {}, nothing to change", user.getId(), target.get());
      return;
    }

    user.setStatus(target.get());
    userRepository.save(user);

    if (target.get() != UserStatus.ACTIVE) {
      biometricService.revokeAllForUser(user.getId());
      activeSessionManager.clearAllSessions(user.getId());
    }

    log.info(
        "Set user {} to {} from backoffice status {} (reason: {})",
        user.getId(),
        target.get(),
        event.getStatus(),
        event.getReason());
  }

  private Optional<UserStatus> toUserStatus(String backofficeStatus) {
    return switch (backofficeStatus.toUpperCase()) {
      case "BLACKLISTED" -> Optional.of(UserStatus.SUSPENDED);
      case "CLOSED" -> Optional.of(UserStatus.DEACTIVATED);
      case "ACTIVE" -> Optional.of(UserStatus.ACTIVE);
      default -> Optional.empty();
    };
  }
}

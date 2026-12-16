package com.fundquest.digitalbanking.config.systemconfig.service;

import static com.fundquest.digitalbanking.common.constant.SystemConfigKeyConstant.*;

import com.fundquest.crypto.service.PluggableEncryptionService;
import com.fundquest.digitalbanking.config.systemconfig.entity.SystemConfig;
import com.fundquest.digitalbanking.config.systemconfig.mapper.SystemConfigMapper;
import com.fundquest.digitalbanking.config.systemconfig.repository.SystemConfigRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
@Slf4j
public class SystemConfigService {

  public static final String FUNDQUEST_CODE = "FUNDQUEST";
  private final PluggableEncryptionService pluggableEncryptionService;
  private final SystemConfigMapper systemConfigMapper;
  private final SystemConfigRepository systemConfigRepository;

  public Map<String, String> initializeAndLoadConfigs() {

    List<SystemConfig> defaultConfigs = buildDefaultConfigs();

    List<SystemConfig> existingConfigs = systemConfigRepository.findAll();

    Map<String, SystemConfig> existingConfigMap =
        existingConfigs.stream()
            .collect(Collectors.toMap(SystemConfig::getConfigKey, Function.identity()));

    List<SystemConfig> updatedConfigs = mergeConfigs(defaultConfigs, existingConfigMap);

    systemConfigRepository.saveAll(updatedConfigs);

    return loadConfigFromDatabase();
  }

  private List<SystemConfig> mergeConfigs(
      List<SystemConfig> defaultConfigs, Map<String, SystemConfig> existingConfigMap) {

    List<SystemConfig> updatedConfigs = new ArrayList<>();

    for (SystemConfig newConfig : defaultConfigs) {
      SystemConfig existingConfig = existingConfigMap.get(newConfig.getConfigKey());

      if (existingConfig != null) {
        if (newConfig.getConfigKey().equals(FUNDQUEST_ENCRYPTION_DELIMITER)) {
          // Keep delimiter as-is
        } else {
          existingConfig.setConfigValue(newConfig.getConfigValue());
          existingConfig.setDescription(newConfig.getDescription());
          existingConfig.setHidden(newConfig.getHidden());
          updatedConfigs.add(existingConfig);
        }
      } else {
        updatedConfigs.add(newConfig);
      }
    }

    return updatedConfigs;
  }

  public Map<String, String> loadConfigFromDatabase() {
    List<SystemConfig> configs = systemConfigRepository.findAll();

    if (configs.isEmpty()) {
      return new HashMap<>();
    }

    Map<String, String> result = new HashMap<>();

    for (SystemConfig config : configs) {
      String decryptedValue = decryptIfNeeded(config).block();
      result.put(config.getConfigKey(), decryptedValue);
    }

    return result;
  }

  private Mono<String> decryptIfNeeded(SystemConfig config) {
    try {
      if (!StringUtils.isBlank(config.getHidden())) {
        return Mono.fromCallable(
                () ->
                    pluggableEncryptionService
                        .getEngine("AES")
                        .decrypt(config.getConfigValue(), config.getHidden()))
            .subscribeOn(Schedulers.boundedElastic())
            .onErrorReturn(config.getConfigValue());
      } else {
        return Mono.just(config.getConfigValue());
      }
    } catch (Exception e) {
      return Mono.just(config.getConfigValue());
    }
  }

  private List<SystemConfig> buildDefaultConfigs() {
    try {
      String hidden = pluggableEncryptionService.getEngine("AES").generateKey().getKey();
      String delimiter =
          pluggableEncryptionService.getEngine("AES").encrypt(FUNDQUEST_CODE, hidden);

      List<SystemConfig> configs = new ArrayList<>();

      configs.add(
          systemConfigMapper.toConfig(
              pluggableEncryptionService.getEngine("AES"),
              FUNDQUEST_ENCRYPTION_EXCLUDED_PATHS,
              "/api/v1/decrypt,/api/v1/encrypt,/api/v1/actuator/health,/health,/api/v1/sra,"
                  + "/api/v1/current-timestamp,/api/v1/stringify,/api/v1/system-config/security",
              "Paths excluded from encryption/decryption",
              false,
              true,
              false));

      configs.add(
          systemConfigMapper.toConfig(
              pluggableEncryptionService.getEngine("AES"),
              OAUTH_RESOURCE_SERVER_RESOURCE_ID,
              "fundquest-service",
              "OAuth resource server ID",
              false,
              true,
              false));

      configs.add(
          systemConfigMapper.toConfig(
              pluggableEncryptionService.getEngine("AES"),
              OAUTH_RESOURCE_SERVER_RESOURCE_IDS,
              "fundquest-service,fundquest-mobile-service,fundquest-backoffice-service",
              "Comma-separated OAuth resource server IDs",
              false,
              true,
              false));

      configs.add(
          systemConfigMapper.toConfig(
              pluggableEncryptionService.getEngine("AES"),
              FUNDQUEST_ENCRYPTION_DELIMITER,
              FUNDQUEST_CODE,
              "Delimiter for key scrambling",
              true,
              true,
              false));

      return configs;

    } catch (Exception e) {
      throw new RuntimeException("Failed to build default configs", e);
    }
  }

  public Optional<SystemConfig> findByConfigKey(String configKey) {
    return systemConfigRepository.findByConfigKey(configKey);
  }

  public SystemConfig save(SystemConfig systemConfig) {
    return systemConfigRepository.save(systemConfig);
  }

  public List<SystemConfig> findAll() {
    return systemConfigRepository.findAll();
  }
}

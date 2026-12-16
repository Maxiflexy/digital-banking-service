package com.fundquest.digitalbanking.config.systemconfig.service;

import com.fundquest.digitalbanking.config.systemconfig.contract.ConfigInitializer;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfigInitializerImpl implements ConfigInitializer {

  private final SystemConfigService systemConfigService;
  private Map<String, String> configCache = new HashMap<>();

  @Override
  public Map<String, String> configCache() {
    return configCache;
  }

  @EventListener(ApplicationReadyEvent.class)
  @Order(2)
  public void init() {
    try {
      configCache = systemConfigService.initializeAndLoadConfigs();
    } catch (Exception ex) {
      log.error("❌ Failed to initialize default configs", ex);
    }
  }

  @Override
  public void reloadCache() {
    try {
      log.info("🔄 Reloading configuration cache...");
      configCache = systemConfigService.loadConfigFromDatabase();
      log.info("✅ Configuration cache reloaded successfully");
    } catch (Exception ex) {
      log.error("❌ Failed to reload default configs", ex);
    }
  }
}

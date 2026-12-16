package com.fundquest.digitalbanking.config.systemconfig.mapper;

import com.fundquest.crypto.engine.EncryptionEngine;
import com.fundquest.digitalbanking.config.systemconfig.entity.SystemConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SystemConfigMapper {

  public SystemConfig toConfig(
      EncryptionEngine encryptionEngine,
      String key,
      String value,
      String description,
      boolean encode,
      boolean canBeUpdated,
      boolean canBeDeleted) {

    SystemConfig systemConfig = new SystemConfig();
    systemConfig.setConfigKey(key);
    systemConfig.setConfigValue(value);
    systemConfig.setCanBeUpdated(canBeUpdated);
    systemConfig.setCanBeDeleted(canBeDeleted);
    systemConfig.setDescription(description);

    if (encode) {
      try {
        String hidden = encryptionEngine.generateKey().getKey();
        systemConfig.setConfigValue(encryptionEngine.encrypt(value, hidden));
        systemConfig.setHidden(hidden);
      } catch (Exception e) {
        throw new RuntimeException("Failed to encode config value", e);
      }
    }

    systemConfig.setCreatedBy("system");
    return systemConfig;
  }
}

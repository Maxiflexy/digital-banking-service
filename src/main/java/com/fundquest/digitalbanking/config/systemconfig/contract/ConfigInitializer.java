package com.fundquest.digitalbanking.config.systemconfig.contract;

import java.util.Map;

public interface ConfigInitializer {
  Map<String, String> configCache();

  void reloadCache();
}

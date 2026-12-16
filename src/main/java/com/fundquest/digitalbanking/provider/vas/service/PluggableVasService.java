package com.fundquest.digitalbanking.provider.vas.service;

import com.fundquest.digitalbanking.provider.vas.VasEngine;
import com.fundquest.digitalbanking.provider.vas.model.VasProvider;
import jakarta.annotation.PostConstruct;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PluggableVasService {

  private final Map<VasProvider, VasEngine> engineRegistry = new EnumMap<>(VasProvider.class);
  private final List<VasEngine> engines;

  @PostConstruct
  public void initialize() {
    for (VasEngine engine : engines) {
      engineRegistry.put(engine.getProvider(), engine);
    }
  }

  public VasEngine getEngine(VasProvider provider) {
    VasEngine engine = engineRegistry.get(provider);
    if (engine == null) {
      throw new IllegalStateException("No VAS engine registered for provider: " + provider);
    }
    return engine;
  }
}

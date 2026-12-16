package com.fundquest.digitalbanking.common.config;

import java.util.Map;
import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;
import org.springframework.security.core.context.SecurityContextHolder;

public class MdcTaskDecorator implements TaskDecorator {

  @Override
  public Runnable decorate(Runnable runnable) {
    Map<String, String> contextMap = MDC.getCopyOfContextMap();
    var securityContext = SecurityContextHolder.getContext();

    return () -> {
      if (contextMap != null) {
        MDC.setContextMap(contextMap);
      }
      SecurityContextHolder.setContext(securityContext);

      try {
        runnable.run();
      } finally {
        MDC.clear();
        SecurityContextHolder.clearContext();
      }
    };
  }
}

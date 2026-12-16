package com.fundquest.digitalbanking.common.config;

import java.util.Map;
import java.util.concurrent.Callable;
import org.slf4j.MDC;

public class MdcTaskWrapper {

  public static Runnable wrap(Runnable task) {
    Map<String, String> contextMap = MDC.getCopyOfContextMap();
    return () -> {
      if (contextMap != null) {
        MDC.setContextMap(contextMap);
      }
      try {
        task.run();
      } finally {
        MDC.clear();
      }
    };
  }

  public static <V> Callable<V> wrap(Callable<V> task) {
    Map<String, String> contextMap = MDC.getCopyOfContextMap();
    return () -> {
      if (contextMap != null) {
        MDC.setContextMap(contextMap);
      }
      try {
        return task.call();
      } finally {
        MDC.clear();
      }
    };
  }
}

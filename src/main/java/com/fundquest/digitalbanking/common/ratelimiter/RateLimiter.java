package com.fundquest.digitalbanking.common.ratelimiter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimiter {

  /**
   * Name of the rate limiter configuration to use Must match a key in application.yml under
   * fundquest.rate-limiters
   */
  String name() default "default";
}

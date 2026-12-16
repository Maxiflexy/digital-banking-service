package com.fundquest.digitalbanking.config;

import com.fundquest.crypto.filter.RequestDecryptionFilter;
import com.fundquest.crypto.filter.ResponseEncryptionFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class FilterConfig {

  private final RequestDecryptionFilter requestDecryptionFilter;
  private final ResponseEncryptionFilter responseEncryptionFilter;

  @Bean
  public FilterRegistrationBean<RequestDecryptionFilter> requestDecryptionFilterRegistration() {
    FilterRegistrationBean<RequestDecryptionFilter> registration = new FilterRegistrationBean<>();
    registration.setFilter(requestDecryptionFilter);
    registration.addUrlPatterns("/api/*");
    registration.setOrder(1);
    registration.setName("requestDecryptionFilter");
    return registration;
  }

  @Bean
  public FilterRegistrationBean<ResponseEncryptionFilter> responseEncryptionFilterRegistration() {
    FilterRegistrationBean<ResponseEncryptionFilter> registration = new FilterRegistrationBean<>();
    registration.setFilter(responseEncryptionFilter);
    registration.addUrlPatterns("/api/*");
    registration.setOrder(2);
    registration.setName("responseEncryptionFilter");
    return registration;
  }
}

package com.fundquest.digitalbanking.security;

import static com.fundquest.digitalbanking.common.constant.AppConstants.CUSTOMER_ACTIVATION_BASE_PATH;
import static com.fundquest.digitalbanking.common.constant.AppConstants.CUSTOMER_ACTIVATION_PIN_ENDPOINT;
import static com.fundquest.digitalbanking.common.constant.AppConstants.CUSTOMER_ACTIVATION_PURPOSE_ENDPOINT;

import com.fundquest.jwt.filter.JwtAuthenticationFilter;
import com.fundquest.jwt.security.JwtAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity()
@RequiredArgsConstructor
public class SecurityConfig {

  private final JwtAuthenticationFilter jwtAuthenticationFilter;
  private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http.csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .cors(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(HttpMethod.OPTIONS, "/**")
                    .permitAll()
                    // Must stay above the onboarding permitAll: these act on the logged-in user
                    .requestMatchers(
                        CUSTOMER_ACTIVATION_BASE_PATH + CUSTOMER_ACTIVATION_PIN_ENDPOINT,
                        CUSTOMER_ACTIVATION_BASE_PATH + CUSTOMER_ACTIVATION_PURPOSE_ENDPOINT)
                    .authenticated()
                    .requestMatchers(
                        "/api/v1/onboarding/**",
                        "/api/v1/sra",
                        "/api/v1/encrypt",
                        "/api/v1/decrypt",
                        "/api/v1/stringify",
                        "/api/v1/auth/login",
                        "/api/v1/auth/refresh",
                        "/api/v1/auth/password-recovery/**",
                        "/api/v1/auth/biometric/login",
                        "/api/v1/auth/initiate-device-verification",
                        "/api/v1/auth/verify-device",
                        "/api/v1/auth/test/unlock/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/api-docs",
                        "/api-docs/**",
                        "/api/v1/diagnostic/server-ip",
                        "/api/v1/ping",
                        "/api/v1/crypto/ping",
                        "/api/v1/kafka/ping",
                        "/api/v1/jwt/ping",
                        "/actuator/health",
                        "/api/v1/system-config/security",
                        "/api/v1/internal/**",
                        "/error")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .exceptionHandling(
            exception -> exception.authenticationEntryPoint(jwtAuthenticationEntryPoint))
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }
}

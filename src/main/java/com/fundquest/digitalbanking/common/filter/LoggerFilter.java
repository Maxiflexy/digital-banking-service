package com.fundquest.digitalbanking.common.filter;

import com.fundquest.digitalbanking.common.helper.ClientHelper;
import com.fundquest.digitalbanking.common.helper.LogHelper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(4)
@RequiredArgsConstructor
@Slf4j
public class LoggerFilter implements Filter {

  private static final String REQUEST_PAYLOAD = "request-payload";
  private static final String RESPONSE_PAYLOAD = "response-payload";
  private static final String REQUEST_PATH = "request-path";
  private static final String REQUEST_METHOD = "request-method";
  private static final String USER_ID = "userId";
  private static final int MAX_REQUEST_LENGTH = 5000;
  private static final int MAX_RESPONSE_LENGTH = 10000;

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {

    HttpServletRequest httpRequest = (HttpServletRequest) request;

    // Store start time
    long startTime = System.currentTimeMillis();
    request.setAttribute("startTime", startTime);

    // Continue filter chain
    chain.doFilter(request, response);

    // Log after response is complete
    String requestPath = httpRequest.getRequestURI();

    // Skip logging for excluded paths
    if (isExcludedPath(requestPath)) {
      return;
    }

    // Get decrypted request body (set by RequestDecryptionFilter)
    String requestPayload = (String) request.getAttribute("DECRYPTED_REQUEST_BODY");

    // Get decrypted response body (set by ResponseEncryptionFilter or ApiAdvice)
    String responsePayload = (String) request.getAttribute("DECRYPTED_RESPONSE_BODY");

    // Calculate execution time
    long executionTime = System.currentTimeMillis() - startTime;

    // Log request
    if (!StringUtils.isBlank(requestPayload)) {
      String truncatedRequest = ClientHelper.truncatePayload(requestPayload, MAX_REQUEST_LENGTH);
      LogHelper.logObject(
          LogHelper.sanitizeString(truncatedRequest),
          REQUEST_PAYLOAD,
          Map.of(
              REQUEST_PATH,
              requestPath,
              REQUEST_METHOD,
              httpRequest.getMethod(),
              USER_ID,
              getUserId(httpRequest),
              "executionTime",
              executionTime + "ms"));
    }

    // Log response
    if (!StringUtils.isBlank(responsePayload)) {
      String truncatedResponse = ClientHelper.truncatePayload(responsePayload, MAX_RESPONSE_LENGTH);
      LogHelper.logObject(
          LogHelper.sanitizeString(truncatedResponse),
          RESPONSE_PAYLOAD,
          Map.of("executionTime", executionTime + "ms"));
    }
  }

  private String getUserId(HttpServletRequest request) {
    // Try to get from request attribute (set by JWT filter)
    String userId = (String) request.getAttribute("userId");
    if (userId != null) {
      return userId;
    }

    // Try to get from security context
    try {
      org.springframework.security.core.Authentication authentication =
          org.springframework.security.core.context.SecurityContextHolder.getContext()
              .getAuthentication();
      if (authentication != null && authentication.isAuthenticated()) {
        return authentication.getName();
      }
    } catch (Exception e) {
      // Ignore
    }

    return "anonymous";
  }

  private boolean isExcludedPath(String path) {
    return path.contains("/swagger-ui")
        || path.contains("/v3/api-docs")
        || path.contains("/actuator")
        || path.contains("/health")
        || path.contains("/favicon.ico")
        || path.contains("/sra")
        || path.contains("/error");
  }
}

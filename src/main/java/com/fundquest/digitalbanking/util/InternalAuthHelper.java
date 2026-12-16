package com.fundquest.digitalbanking.util;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.UNAUTHORIZED;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/** Validates the X-Internal-Key header on service-to-service endpoints. */
@Component
public class InternalAuthHelper {

  @Value("${internal.auth.header-value:}")
  private String internalAuthHeaderValue;

  public boolean isAuthorized(String header) {
    return StringUtils.isNotBlank(internalAuthHeaderValue)
        && StringUtils.equals(internalAuthHeaderValue, header);
  }

  public <T> ResponseEntity<ApiResponseJson<T>> unauthorized() {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(
            ClientHelper.buildResponse(
                "Unauthorized internal request",
                "Provided internal header is invalid",
                null,
                false,
                UNAUTHORIZED));
  }
}

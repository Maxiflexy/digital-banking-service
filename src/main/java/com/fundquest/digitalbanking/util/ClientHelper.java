package com.fundquest.digitalbanking.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ClientHelper {

  public static final ObjectMapper OBJECT_MAPPER =
      new ObjectMapper()
          .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
          .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
          .registerModule(new JavaTimeModule());

  public static <T> ApiResponseJson<T> buildResponse(
      String message, String description, T data, boolean success) {
    return ApiResponseJson.<T>builder()
        .success(success)
        .responseMessage(message)
        .description(description)
        .data(data)
        .build();
  }

  public static <T> ApiResponseJson<T> buildResponse(
      String message, String description, T data, boolean success, String errorCode) {
    return ApiResponseJson.<T>builder()
        .success(success)
        .responseMessage(message)
        .description(description)
        .data(data)
        .errorCode(errorCode)
        .build();
  }

  public static <T> ApiResponseJson<T> buildSuccessResponse(T data) {
    return buildResponse("Success", "", data, true);
  }

  public static <T> ApiResponseJson<T> buildErrorResponse(String message) {
    return buildResponse(message, "", null, false);
  }

  public static <T> ApiResponseJson<T> buildErrorResponse(String message, String errorCode) {
    return buildResponse(message, "", null, false, errorCode);
  }
}

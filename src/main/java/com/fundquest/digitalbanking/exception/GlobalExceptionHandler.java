package com.fundquest.digitalbanking.exception;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.util.ClientHelper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.UnexpectedRollbackException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler(RegistrationException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleRegistrationException(
      RegistrationException ex) {
    log.error("Registration error: {} - {}", ex.getErrorCode(), ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(ex.getMessage(), ex.getErrorCode());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(SessionException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleSessionException(SessionException ex) {
    log.error("Session error: {} - {}", ex.getErrorCode(), ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(ex.getMessage(), ex.getErrorCode());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(IdentityVerificationException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleIdentityVerificationException(
      IdentityVerificationException ex) {
    log.error("Identity verification error: {} - {}", ex.getErrorCode(), ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(ex.getMessage(), ex.getErrorCode());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(AccountLockedException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleAccountLockedException(
      AccountLockedException ex) {
    log.warn("Account locked: {} - {}", ex.getErrorCode(), ex.getMessage());
    Map<String, Object> metadata = new LinkedHashMap<>();
    metadata.put("lockoutDurationSeconds", ex.getLockoutDurationSeconds());
    metadata.put("lockoutExpiresAt", ex.getLockoutExpiresAt().toString());
    ApiResponseJson<Void> response =
        ApiResponseJson.<Void>builder()
            .success(false)
            .responseMessage(ex.getMessage())
            .description(ex.getMessage())
            .errorCode(ex.getErrorCode())
            .metadata(metadata)
            .build();
    return ResponseEntity.status(HttpStatus.LOCKED).body(response);
  }

  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleAuthenticationException(
      AuthenticationException ex) {
    log.error("Authentication error: {} - {}", ex.getErrorCode(), ex.getMessage());
    if (ex.getAttemptsLeft() != null) {
      Map<String, Object> metadata = new LinkedHashMap<>();
      metadata.put("attemptsLeft", ex.getAttemptsLeft());
      ApiResponseJson<Void> response =
          ApiResponseJson.<Void>builder()
              .success(false)
              .responseMessage(ex.getMessage())
              .errorCode(ex.getErrorCode())
              .metadata(metadata)
              .build();
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(ex.getMessage(), ex.getErrorCode());
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
  }

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleResourceNotFoundException(
      ResourceNotFoundException ex) {
    log.error("Resource not found: {} - {}", ex.getErrorCode(), ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(ex.getMessage(), ex.getErrorCode());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
  }

  @ExceptionHandler(BadRequestException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleBadRequestException(BadRequestException ex) {
    log.error("Bad request: {} - {}", ex.getErrorCode(), ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(ex.getMessage(), ex.getErrorCode());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(DigitalBankingException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleDigitalBankingException(
      DigitalBankingException ex) {
    log.error("Digital banking error: {} - {}", ex.getErrorCode(), ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(ex.getMessage(), ex.getErrorCode());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleValidationExceptions(
      MethodArgumentNotValidException ex) {
    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult()
        .getAllErrors()
        .forEach(
            (error) -> {
              String fieldName = ((FieldError) error).getField();
              String errorMessage = error.getDefaultMessage();
              errors.put(fieldName, errorMessage);
            });

    String errorMessage = "Validation failed: " + errors;
    log.error("Validation error: {}", errorMessage);

    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(errorMessage, VALIDATION_ERROR);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleIllegalArgumentException(
      IllegalArgumentException ex) {
    log.error("Illegal argument: {}", ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(ex.getMessage(), INVALID_REQUEST);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleIllegalStateException(
      IllegalStateException ex) {
    log.error("Illegal state: {}", ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(ex.getMessage(), INVALID_REQUEST);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleAccessDeniedException(
      AccessDeniedException ex) {
    log.error("Access denied: {}", ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(
            "Access denied. You do not have permission to perform this action", ACCESS_DENIED);
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
  }

  @ExceptionHandler(RateLimitException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleRateLimitException(RateLimitException ex) {
    log.error("Rate limit error: {} - {}", ex.getErrorCode(), ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(ex.getMessage(), ex.getErrorCode());
    return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
  }

  @ExceptionHandler(UnexpectedRollbackException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleUnexpectedRollbackException(
      UnexpectedRollbackException ex) {
    log.error("Transaction rollback exception: {}", ex.getMessage(), ex);

    Throwable rootCause = getRootCause(ex);

    if (rootCause instanceof DigitalBankingException digitalBankingEx) {
      ApiResponseJson<Void> response =
          ClientHelper.buildErrorResponse(
              digitalBankingEx.getMessage(), digitalBankingEx.getErrorCode());
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(
            "A transaction error occurred while processing your request", INTERNAL_ERROR);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleDataIntegrityViolationException(
      DataIntegrityViolationException ex) {
    log.error("Data integrity violation: {}", ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse("Data integrity violation occurred", DATABASE_ERROR);
    return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleHttpMessageNotReadableException(
      HttpMessageNotReadableException ex) {
    log.error("Malformed JSON request: {}", ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse("Invalid or malformed request body", INVALID_REQUEST);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleMissingServletRequestParameterException(
      MissingServletRequestParameterException ex) {
    log.error("Missing required parameter: {}", ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(
            "Missing required parameter: " + ex.getParameterName(), VALIDATION_ERROR);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleConstraintViolationException(
      ConstraintViolationException ex) {
    log.error("Constraint violation: {}", ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse("Validation constraint violated", VALIDATION_ERROR);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleHttpRequestMethodNotSupportedException(
      HttpRequestMethodNotSupportedException ex) {
    log.error("HTTP method not supported: {}", ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(
            "HTTP method not supported: " + ex.getMethod(), INVALID_REQUEST);
    return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(response);
  }

  @ExceptionHandler(EntityNotFoundException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleEntityNotFoundException(
      EntityNotFoundException ex) {
    log.error("Entity not found: {}", ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(ex.getMessage(), RESOURCE_NOT_FOUND);
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
  }

  @ExceptionHandler(RuntimeException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleRuntimeException(RuntimeException ex) {
    log.error("Runtime exception: {}", ex.getMessage(), ex);
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse("An internal error occurred", INTERNAL_ERROR);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponseJson<Void>> handleGenericException(Exception ex) {
    log.error("Unexpected error occurred", ex);
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse("An unexpected error occurred", INTERNAL_ERROR);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
  }

  @ExceptionHandler(AddressVerificationException.class)
  public ResponseEntity<ApiResponseJson<Void>> handleAddressVerificationException(
      AddressVerificationException ex) {
    log.error("Address verification error: {} - {}", ex.getErrorCode(), ex.getMessage());
    ApiResponseJson<Void> response =
        ClientHelper.buildErrorResponse(ex.getMessage(), ex.getErrorCode());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  /** Utility method to extract the root cause from exception chain */
  private Throwable getRootCause(Throwable throwable) {
    Throwable cause = throwable;
    while (cause.getCause() != null && cause.getCause() != cause) {
      cause = cause.getCause();
    }
    return cause;
  }
}

package com.fundquest.digitalbanking.identityverification.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.*;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fundquest.digitalbanking.exception.IdentityVerificationException;
import com.fundquest.digitalbanking.identityverification.dto.request.IdentityVerificationRequest;
import com.fundquest.digitalbanking.identityverification.dto.request.SelfieVerificationRequest;
import com.fundquest.digitalbanking.identityverification.dto.response.*;
import com.fundquest.digitalbanking.identityverification.dto.response.InternalAddressSuggestResponse.Suggestion;
import com.fundquest.digitalbanking.identityverification.dto.response.InternalDocumentAnalyzeResponse.DocumentAnalyzeData;
import com.fundquest.digitalbanking.models.enumeration.AddressDocumentType;
import com.fundquest.digitalbanking.usermanagement.dto.response.LgasResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdentityVerificationService {

  private final WebClient.Builder webClientBuilder;

  @Value("${identity-verification.base-url}")
  private String baseUrl;

  @Value("${identity-verification.api-key}")
  private String apiKey;

  @Value("${identity-verification.timeout-seconds:60}")
  private int timeoutSeconds;

  @Value("${identity-verification.selfie-timeout-seconds:120}")
  private int selfieTimeoutSeconds;

  @Value("${identity-verification.retry-attempts:2}")
  private int retryAttempts;

  @Value("${identity-verification.retry-delay-seconds:2}")
  private int retryDelaySeconds;

  /** Verifies BVN by calling internal identity verification service */
  public IdentityVerificationResponse verifyBvn(String bvn) {
    try {
      String url = baseUrl + IV_BVN_LOOKUP_PATH;

      IdentityVerificationRequest request = IdentityVerificationRequest.builder().bvn(bvn).build();

      log.info("Calling identity verification service for BVN verification");

      IdentityVerificationResponse response =
          webClientBuilder
              .build()
              .post()
              .uri(url)
              .header(IV_API_KEY_HEADER, apiKey)
              .header(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE_JSON)
              .bodyValue(request)
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  clientResponse -> {
                    log.error("BVN verification failed: HTTP {}", clientResponse.statusCode());
                    return Mono.error(
                        new IdentityVerificationException(
                            MSG_BVN_VERIFICATION_FAILED, BVN_VERIFICATION_FAILED));
                  })
              .bodyToMono(IdentityVerificationResponse.class)
              .timeout(Duration.ofSeconds(timeoutSeconds))
              .block();

      if (response == null) {
        log.error("BVN verification returned null response");
        throw new IdentityVerificationException(
            MSG_BVN_VERIFICATION_FAILED, BVN_VERIFICATION_FAILED);
      }

      if (!response.getSuccess()) {
        log.error("BVN verification failed: {}", response.getMessage());
        throw new IdentityVerificationException(
            MSG_BVN_VERIFICATION_FAILED, BVN_VERIFICATION_FAILED);
      }

      if (response.getData() == null || response.getData().getBvnData() == null) {
        log.error("BVN verification returned incomplete data");
        throw new IdentityVerificationException(
            MSG_BVN_VERIFICATION_FAILED, BVN_VERIFICATION_FAILED);
      }

      String verificationStatus = response.getData().getVerificationStatus();
      if (!IV_VERIFICATION_STATUS_SUCCESS.equalsIgnoreCase(verificationStatus)) {
        log.error("BVN verification status not successful: {}", verificationStatus);
        throw new IdentityVerificationException(
            MSG_BVN_VERIFICATION_FAILED, BVN_VERIFICATION_FAILED);
      }

      log.info("BVN verification successful via provider: {}", response.getProvider());
      return response;

    } catch (IdentityVerificationException e) {
      throw e;
    } catch (Exception e) {
      log.error("Unexpected error during BVN verification: {}", e.getMessage());
      throw new IdentityVerificationException(MSG_BVN_VERIFICATION_FAILED, BVN_VERIFICATION_FAILED);
    }
  }

  public IdentityVerificationResponse verifyNin(String nin) {
    try {
      String url = baseUrl + IV_NIN_LOOKUP_PATH;

      IdentityVerificationRequest request = IdentityVerificationRequest.builder().nin(nin).build();

      log.info("Calling identity verification service for NIN verification");

      IdentityVerificationResponse response =
          webClientBuilder
              .build()
              .post()
              .uri(url)
              .header(IV_API_KEY_HEADER, apiKey)
              .header(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE_JSON)
              .bodyValue(request)
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  clientResponse -> {
                    log.error("NIN verification failed: HTTP {}", clientResponse.statusCode());
                    return Mono.error(
                        new IdentityVerificationException(
                            MSG_NIN_VERIFICATION_FAILED, NIN_VERIFICATION_FAILED));
                  })
              .bodyToMono(IdentityVerificationResponse.class)
              .timeout(Duration.ofSeconds(timeoutSeconds))
              .block();

      if (response == null) {
        log.error("NIN verification returned null response");
        throw new IdentityVerificationException(
            MSG_NIN_VERIFICATION_FAILED, NIN_VERIFICATION_FAILED);
      }

      if (!response.getSuccess()) {
        log.error("NIN verification failed: {}", response.getMessage());
        throw new IdentityVerificationException(
            MSG_NIN_VERIFICATION_FAILED, NIN_VERIFICATION_FAILED);
      }

      if (response.getData() == null || response.getData().getNinData() == null) {
        log.error("NIN verification returned incomplete data");
        throw new IdentityVerificationException(
            MSG_NIN_VERIFICATION_FAILED, NIN_VERIFICATION_FAILED);
      }

      String verificationStatus = response.getData().getVerificationStatus();
      if (!IV_VERIFICATION_STATUS_SUCCESS.equalsIgnoreCase(verificationStatus)) {
        log.error("NIN verification status not successful: {}", verificationStatus);
        throw new IdentityVerificationException(
            MSG_NIN_VERIFICATION_FAILED, NIN_VERIFICATION_FAILED);
      }

      log.info("NIN verification successful via provider: {}", response.getProvider());
      return response;

    } catch (IdentityVerificationException e) {
      throw e;
    } catch (Exception e) {
      log.error("Unexpected error during NIN verification: {}", e.getMessage());
      throw new IdentityVerificationException(MSG_NIN_VERIFICATION_FAILED, NIN_VERIFICATION_FAILED);
    }
  }

  /** Verifies selfie matches BVN photo */
  public boolean verifySelfieWithBvn(String selfieBase64, String bvn) {
    try {
      String url = baseUrl + IV_BVN_SELFIE_PATH;

      SelfieVerificationRequest request =
          SelfieVerificationRequest.builder().selfieImage(selfieBase64).bvn(bvn).build();

      log.info("Calling identity verification service for BVN selfie verification");

      SelfieVerificationResponse response =
          webClientBuilder
              .build()
              .post()
              .uri(url)
              .header(IV_API_KEY_HEADER, apiKey)
              .header(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE_JSON)
              .bodyValue(request)
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  clientResponse -> {
                    log.error(
                        "BVN selfie verification failed: HTTP {}", clientResponse.statusCode());
                    return Mono.error(
                        new IdentityVerificationException(
                            MSG_SELFIE_VERIFICATION_FAILED, SELFIE_VERIFICATION_FAILED));
                  })
              .bodyToMono(SelfieVerificationResponse.class)
              .timeout(Duration.ofSeconds(selfieTimeoutSeconds))
              .block();

      if (response == null) {
        log.error("BVN selfie verification returned null response");
        return false;
      }

      if (!response.getSuccess()) {
        log.error("BVN selfie verification failed: {}", response.getMessage());
        return false;
      }

      return response.getData() != null
          && response.getData().getSelfieVerification() != null
          && response.getData().getSelfieVerification().isMatch();

    } catch (Exception e) {
      log.error("Unexpected error during BVN selfie verification: {}", e.getMessage());
      return false;
    }
  }

  /** Verifies selfie matches NIN photo */
  public boolean verifySelfieWithNin(String selfieBase64, String nin) {
    try {
      String url = baseUrl + IV_NIN_SELFIE_PATH;

      SelfieVerificationRequest request =
          SelfieVerificationRequest.builder().selfieImage(selfieBase64).nin(nin).build();

      log.info("Calling identity verification service for NIN selfie verification");

      SelfieVerificationResponse response =
          webClientBuilder
              .build()
              .post()
              .uri(url)
              .header(IV_API_KEY_HEADER, apiKey)
              .header(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE_JSON)
              .bodyValue(request)
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  clientResponse -> {
                    log.error(
                        "NIN selfie verification failed: HTTP {}", clientResponse.statusCode());
                    return Mono.error(
                        new IdentityVerificationException(
                            MSG_SELFIE_VERIFICATION_FAILED, SELFIE_VERIFICATION_FAILED));
                  })
              .bodyToMono(SelfieVerificationResponse.class)
              .timeout(Duration.ofSeconds(selfieTimeoutSeconds))
              .block();

      if (response == null) {
        log.error("NIN selfie verification returned null response");
        return false;
      }

      if (!response.getSuccess()) {
        log.error("NIN selfie verification failed: {}", response.getMessage());
        return false;
      }

      return response.getData() != null
          && response.getData().getSelfieVerification() != null
          && response.getData().getSelfieVerification().isMatch();

    } catch (Exception e) {
      log.error("Unexpected error during NIN selfie verification: {}", e.getMessage());
      return false;
    }
  }

  public List<String> getStates() {
    try {
      String url = baseUrl + IV_STATES_PATH;
      log.info("Fetching states from identity verification service");

      InternalStatesResponse response =
          webClientBuilder
              .build()
              .get()
              .uri(url)
              .header(IV_API_KEY_HEADER, apiKey)
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  clientResponse ->
                      Mono.error(
                          new IdentityVerificationException(
                              MSG_STATES_FETCH_FAILED, STATES_FETCH_FAILED)))
              .bodyToMono(InternalStatesResponse.class)
              .timeout(Duration.ofSeconds(timeoutSeconds))
              .block();

      if (response == null
          || !Boolean.TRUE.equals(response.getSuccess())
          || response.getData() == null) {
        throw new IdentityVerificationException(MSG_STATES_FETCH_FAILED, STATES_FETCH_FAILED);
      }

      return response.getData().getStates();

    } catch (IdentityVerificationException e) {
      throw e;
    } catch (Exception e) {
      log.error("Unexpected error fetching states: {}", e.getMessage());
      throw new IdentityVerificationException(MSG_STATES_FETCH_FAILED, STATES_FETCH_FAILED);
    }
  }

  public LgasResponse getLgas(String state) {
    try {
      String url = baseUrl + IV_LGAS_PATH;
      log.info("Fetching LGAs for state: {}", state);

      InternalLgasResponse response =
          webClientBuilder
              .build()
              .get()
              .uri(url + "?state=" + state)
              .header(IV_API_KEY_HEADER, apiKey)
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  clientResponse ->
                      Mono.error(
                          new IdentityVerificationException(
                              MSG_LGAS_FETCH_FAILED, LGAS_FETCH_FAILED)))
              .bodyToMono(InternalLgasResponse.class)
              .timeout(Duration.ofSeconds(timeoutSeconds))
              .block();

      if (response == null
          || !Boolean.TRUE.equals(response.getSuccess())
          || response.getData() == null) {
        throw new IdentityVerificationException(MSG_LGAS_FETCH_FAILED, LGAS_FETCH_FAILED);
      }

      return LgasResponse.builder()
          .state(response.getData().getState())
          .lgas(response.getData().getLgas())
          .build();

    } catch (IdentityVerificationException e) {
      throw e;
    } catch (Exception e) {
      log.error("Unexpected error fetching LGAs: {}", e.getMessage());
      throw new IdentityVerificationException(MSG_LGAS_FETCH_FAILED, LGAS_FETCH_FAILED);
    }
  }

  public String reverseGeocode(String lat, String lng) {
    try {
      String url = baseUrl + IV_REVERSE_GEOCODE_PATH;
      Map<String, String> requestBody = Map.of("lat", lat, "lng", lng);
      log.info("Reverse geocoding coordinates: {}, {}", lat, lng);

      InternalReverseGeocodeResponse response =
          webClientBuilder
              .build()
              .post()
              .uri(url)
              .header(IV_API_KEY_HEADER, apiKey)
              .header(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE_JSON)
              .bodyValue(requestBody)
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  clientResponse ->
                      Mono.error(
                          new IdentityVerificationException(
                              MSG_REVERSE_GEOCODE_FAILED, REVERSE_GEOCODE_FAILED)))
              .bodyToMono(InternalReverseGeocodeResponse.class)
              .timeout(Duration.ofSeconds(timeoutSeconds))
              .block();

      if (response == null
          || !Boolean.TRUE.equals(response.getSuccess())
          || response.getData() == null) {
        throw new IdentityVerificationException(MSG_REVERSE_GEOCODE_FAILED, REVERSE_GEOCODE_FAILED);
      }

      return response.getData().getFormattedAddress();

    } catch (IdentityVerificationException e) {
      throw e;
    } catch (Exception e) {
      log.error("Unexpected error during reverse geocode: {}", e.getMessage());
      throw new IdentityVerificationException(MSG_REVERSE_GEOCODE_FAILED, REVERSE_GEOCODE_FAILED);
    }
  }

  public List<String> suggestAddress(String input) {
    try {
      String url = baseUrl + IV_ADDRESS_SUGGEST_PATH;
      Map<String, String> requestBody = Map.of("input", input);
      log.info("Fetching address suggestions for input: {}", input);

      InternalAddressSuggestResponse response =
          webClientBuilder
              .build()
              .post()
              .uri(url)
              .header(IV_API_KEY_HEADER, apiKey)
              .header(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE_JSON)
              .bodyValue(requestBody)
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  clientResponse ->
                      Mono.error(
                          new IdentityVerificationException(
                              MSG_ADDRESS_SUGGEST_FAILED, ADDRESS_SUGGEST_FAILED)))
              .bodyToMono(InternalAddressSuggestResponse.class)
              .timeout(Duration.ofSeconds(timeoutSeconds))
              .block();

      if (response == null
          || !Boolean.TRUE.equals(response.getSuccess())
          || response.getData() == null
          || response.getData().getSuggestions() == null) {
        throw new IdentityVerificationException(MSG_ADDRESS_SUGGEST_FAILED, ADDRESS_SUGGEST_FAILED);
      }

      return response.getData().getSuggestions().stream().map(Suggestion::getFullText).toList();

    } catch (IdentityVerificationException e) {
      throw e;
    } catch (Exception e) {
      log.error("Unexpected error fetching address suggestions: {}", e.getMessage());
      throw new IdentityVerificationException(MSG_ADDRESS_SUGGEST_FAILED, ADDRESS_SUGGEST_FAILED);
    }
  }

  public InternalDocumentUploadResponse.UploadData uploadDocument(MultipartFile file) {
    try {
      String url = baseUrl + IV_DOCUMENT_UPLOAD_PATH;
      log.info("Uploading document to internal service");

      MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();
      bodyBuilder.part("file", file.getResource());

      InternalDocumentUploadResponse response =
          webClientBuilder
              .build()
              .post()
              .uri(url)
              .header(IV_API_KEY_HEADER, apiKey)
              .contentType(MediaType.MULTIPART_FORM_DATA)
              .bodyValue(bodyBuilder.build())
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  clientResponse ->
                      Mono.error(
                          new IdentityVerificationException(
                              MSG_DOCUMENT_UPLOAD_FAILED, DOCUMENT_UPLOAD_FAILED)))
              .bodyToMono(InternalDocumentUploadResponse.class)
              .timeout(Duration.ofSeconds(timeoutSeconds))
              .block();

      if (response == null
          || !Boolean.TRUE.equals(response.getSuccess())
          || response.getData() == null) {
        throw new IdentityVerificationException(MSG_DOCUMENT_UPLOAD_FAILED, DOCUMENT_UPLOAD_FAILED);
      }

      log.info("Document uploaded successfully: {}", response.getData().getFileName());
      return response.getData();

    } catch (IdentityVerificationException e) {
      throw e;
    } catch (Exception e) {
      log.error("Unexpected error uploading document: {}", e.getMessage());
      throw new IdentityVerificationException(MSG_DOCUMENT_UPLOAD_FAILED, DOCUMENT_UPLOAD_FAILED);
    }
  }

  public JsonNode verifyAddressDocument(String fileUrl, AddressDocumentType documentType) {
    try {
      String url = resolveDocumentVerificationUrl(documentType);
      Object requestBody = buildDocumentVerificationRequest(fileUrl, documentType);

      log.info("Verifying address document - type: {}, url: {}", documentType, fileUrl);

      InternalDocumentVerificationResponse response =
          webClientBuilder
              .build()
              .post()
              .uri(url)
              .header(IV_API_KEY_HEADER, apiKey)
              .header(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE_JSON)
              .bodyValue(requestBody)
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  clientResponse ->
                      Mono.error(
                          new IdentityVerificationException(
                              MSG_DOCUMENT_VERIFICATION_FAILED, DOCUMENT_VERIFICATION_FAILED)))
              .bodyToMono(InternalDocumentVerificationResponse.class)
              .timeout(Duration.ofSeconds(timeoutSeconds))
              .block();

      if (response == null || !Boolean.TRUE.equals(response.getSuccess())) {
        throw new IdentityVerificationException(
            MSG_DOCUMENT_VERIFICATION_FAILED, DOCUMENT_VERIFICATION_FAILED);
      }

      log.info("Document verification response for type {}: {}", documentType, response);
      return response.getData();

    } catch (IdentityVerificationException e) {
      throw e;
    } catch (Exception e) {
      log.error("Unexpected error during document verification: {}", e.getMessage());
      throw new IdentityVerificationException(
          MSG_DOCUMENT_VERIFICATION_FAILED, DOCUMENT_VERIFICATION_FAILED);
    }
  }

  private String resolveDocumentVerificationUrl(AddressDocumentType documentType) {
    return switch (documentType) {
      case ELECTRICITY_BILL, WASTE_BILL -> baseUrl + IV_UTILITY_BILL_VERIFY_PATH;
      case BANK_STATEMENT -> baseUrl + IV_BUSINESS_DOCUMENT_VERIFY_PATH;
      case RENT_RECEIPT -> baseUrl + IV_DOCUMENT_ANALYZE_PATH;
    };
  }

  private Object buildDocumentVerificationRequest(
      String fileUrl, AddressDocumentType documentType) {
    return switch (documentType) {
      case ELECTRICITY_BILL, WASTE_BILL, BANK_STATEMENT -> Map.of("inputValue", fileUrl);
      case RENT_RECEIPT -> Map.of("imageFrontSide", fileUrl);
    };
  }

  public DocumentAnalyzeData analyzeIdentityDocument(String fileUrl) {
    try {
      String url = baseUrl + IV_DOCUMENT_ANALYZE_PATH;
      Map<String, String> requestBody = Map.of("imageFrontSide", fileUrl);

      log.info("Analyzing identity document at url: {}", fileUrl);

      InternalDocumentAnalyzeResponse response =
          webClientBuilder
              .build()
              .post()
              .uri(url)
              .header(IV_API_KEY_HEADER, apiKey)
              .header(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE_JSON)
              .bodyValue(requestBody)
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  clientResponse ->
                      Mono.error(
                          new IdentityVerificationException(
                              MSG_DOCUMENT_VERIFICATION_FAILED, DOCUMENT_VERIFICATION_FAILED)))
              .bodyToMono(InternalDocumentAnalyzeResponse.class)
              .timeout(Duration.ofSeconds(timeoutSeconds))
              .block();

      if (response == null
          || !Boolean.TRUE.equals(response.getSuccess())
          || response.getData() == null) {
        throw new IdentityVerificationException(
            MSG_DOCUMENT_VERIFICATION_FAILED, DOCUMENT_VERIFICATION_FAILED);
      }

      log.info("Identity document analyzed successfully via provider: {}", response.getProvider());
      return response.getData();

    } catch (IdentityVerificationException e) {
      throw e;
    } catch (Exception e) {
      log.error("Unexpected error during identity document analysis: {}", e.getMessage());
      throw new IdentityVerificationException(
          MSG_DOCUMENT_VERIFICATION_FAILED, DOCUMENT_VERIFICATION_FAILED);
    }
  }

  /** Health check for identity verification service */
  public boolean isServiceAvailable() {
    try {
      // TODO: Implement health check endpoint if available
      return true;
    } catch (Exception e) {
      log.error("Identity verification service health check failed", e);
      return false;
    }
  }
}

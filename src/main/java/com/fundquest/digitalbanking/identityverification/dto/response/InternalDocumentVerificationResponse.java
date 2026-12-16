package com.fundquest.digitalbanking.identityverification.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InternalDocumentVerificationResponse {

  private Boolean success;
  private JsonNode data;
  private String message;
  private String provider;
  private String timestamp;
}

package com.fundquest.digitalbanking.identityverification.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InternalDocumentAnalyzeResponse {

  private Boolean success;
  private DocumentAnalyzeData data;
  private String message;
  private String provider;
  private String timestamp;

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class DocumentAnalyzeData {

    private String reason;

    @JsonProperty("cache_key")
    private String cacheKey;

    @JsonProperty("overall_status")
    private Integer overallStatus;

    @JsonProperty("document_name")
    private String documentName;

    @JsonProperty("text_data")
    private List<TextDataField> textData;
  }

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class TextDataField {

    private Integer status;
    private String value;

    @JsonProperty("field_name")
    private String fieldName;

    @JsonProperty("field_key")
    private String fieldKey;
  }
}

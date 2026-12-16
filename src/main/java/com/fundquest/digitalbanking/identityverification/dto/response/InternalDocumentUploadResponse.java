package com.fundquest.digitalbanking.identityverification.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InternalDocumentUploadResponse {
  private Boolean success;
  private String message;
  private UploadData data;

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class UploadData {
    private String fileName;
    private String fileUrl;
    private String contentType;
    private Long fileSizeBytes;
  }
}

package com.fundquest.digitalbanking.usermanagement.dto.response;

import com.fundquest.digitalbanking.models.enumeration.IdentityDocumentType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Tier3IdentityDocumentUploadResponse {

  private String fileName;
  private String fileUrl;
  private String contentType;
  private Long fileSizeBytes;
  private IdentityDocumentType documentType;
  private String message;
}

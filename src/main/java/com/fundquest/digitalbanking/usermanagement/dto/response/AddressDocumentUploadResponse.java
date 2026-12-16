package com.fundquest.digitalbanking.usermanagement.dto.response;

import com.fundquest.digitalbanking.models.enumeration.AddressDocumentType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AddressDocumentUploadResponse {
  private String fileName;
  private String fileUrl;
  private String contentType;
  private Long fileSizeBytes;
  private AddressDocumentType documentType;
  private String message;
}

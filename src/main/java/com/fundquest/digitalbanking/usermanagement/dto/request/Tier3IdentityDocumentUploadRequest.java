package com.fundquest.digitalbanking.usermanagement.dto.request;

import com.fundquest.digitalbanking.models.enumeration.IdentityDocumentType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class Tier3IdentityDocumentUploadRequest {

  @NotNull(
      message =
          "Identity document type is required: NATIONAL_ID | INTERNATIONAL_PASSPORT | VOTERS_CARD | DRIVERS_LICENSE")
  private IdentityDocumentType documentType;

  @NotNull(message = "File is required") private MultipartFile file;
}

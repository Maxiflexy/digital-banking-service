package com.fundquest.digitalbanking.usermanagement.dto.request;

import com.fundquest.digitalbanking.models.enumeration.AddressDocumentType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ChangeAddressDocumentRequest {

  @NotNull(message = "Document type is required") private AddressDocumentType documentType;

  @NotNull(message = "File is required") private MultipartFile file;
}

package com.fundquest.digitalbanking.usermanagement.dto.response;

import com.fundquest.digitalbanking.models.enumeration.IdentityDocumentType;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IdentityDocumentTypesResponse {
  private List<IdentityDocumentType> documentTypes;
}

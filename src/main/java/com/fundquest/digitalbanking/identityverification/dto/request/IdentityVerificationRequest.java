package com.fundquest.digitalbanking.identityverification.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IdentityVerificationRequest {
  private String bvn;
  private String nin;
}

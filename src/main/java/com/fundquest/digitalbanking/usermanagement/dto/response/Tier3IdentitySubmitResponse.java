package com.fundquest.digitalbanking.usermanagement.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Tier3IdentitySubmitResponse {

  private String message;
  private String cacheKey;
}

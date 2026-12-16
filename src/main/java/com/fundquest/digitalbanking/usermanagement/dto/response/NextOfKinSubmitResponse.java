package com.fundquest.digitalbanking.usermanagement.dto.response;

import com.fundquest.digitalbanking.models.enumeration.AccountTier;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NextOfKinSubmitResponse {

  private String message;
  private AccountTier accountTier;
}

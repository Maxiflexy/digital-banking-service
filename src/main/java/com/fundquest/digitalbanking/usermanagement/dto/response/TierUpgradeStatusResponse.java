package com.fundquest.digitalbanking.usermanagement.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fundquest.digitalbanking.models.enumeration.AddressStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TierUpgradeStatusResponse {
  private Boolean isBvnVerified;
  private Boolean isNinVerified;
  private Boolean updateAddress;
  private AddressStatus addressStatus;
  private String state;
  private String lga;
  private String address;
  private String landmark;
}

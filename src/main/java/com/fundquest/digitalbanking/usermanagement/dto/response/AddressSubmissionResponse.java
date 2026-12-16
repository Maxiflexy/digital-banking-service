package com.fundquest.digitalbanking.usermanagement.dto.response;

import com.fundquest.digitalbanking.models.enumeration.AddressStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AddressSubmissionResponse {
  private String addressId;
  private String state;
  private String lga;
  private String address;
  private String landmark;
  private AddressStatus addressStatus;
}

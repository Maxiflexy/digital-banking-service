package com.fundquest.digitalbanking.onboarding.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Stored in Redis during the existing customer onboarding flow. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExistingCustomerCacheData {

  private String accountNumber;
  private Integer cbaCustomerId;
  private String cbaCustomerCode;
  private String firstName;
  private String lastName;
  private String phoneNumber;
  private String accountStatus;
  private String bvn;
  private String nin;
}

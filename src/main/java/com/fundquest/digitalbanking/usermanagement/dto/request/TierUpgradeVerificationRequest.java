package com.fundquest.digitalbanking.usermanagement.dto.request;

import lombok.Data;

@Data
public class TierUpgradeVerificationRequest {

  private String bvn;
  private String nin;
}

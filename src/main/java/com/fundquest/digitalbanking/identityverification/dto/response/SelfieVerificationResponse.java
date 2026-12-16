package com.fundquest.digitalbanking.identityverification.dto.response;

import lombok.Data;

@Data
public class SelfieVerificationResponse {
  private Boolean success;
  private String message;
  private String provider;
  private String timestamp;
  private SelfieVerificationData data;

  @Data
  public static class SelfieVerificationData {
    private String verificationStatus;
    private String selfieImageUrl;
    private SelfieVerification selfieVerification;

    @Data
    public static class SelfieVerification {
      private double confidenceValue;
      private boolean match;
    }
  }
}

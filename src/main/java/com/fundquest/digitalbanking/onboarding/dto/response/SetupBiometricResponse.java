package com.fundquest.digitalbanking.onboarding.dto.response;

import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SetupBiometricResponse {

  private String message;

  /**
   * The plaintext biometric token. Store this in the device's secure storage (iOS Keychain /
   * Android Keystore), protected by biometric unlock. This is the ONLY time this value is returned
   * — it is never stored on the server.
   */
  private String biometricToken;

  private OffsetDateTime expiresAt;
}

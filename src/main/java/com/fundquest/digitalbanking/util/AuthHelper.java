package com.fundquest.digitalbanking.util;

import com.fundquest.digitalbanking.onboarding.dto.request.DeviceInfo;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import lombok.experimental.UtilityClass;

@UtilityClass
public class AuthHelper {

  private static final String PASSWORD_RECOVERY_OTP_PREFIX = "password-recovery:otp:";
  private static final String PASSWORD_RECOVERY_SESSION_PREFIX = "password-recovery:session:";
  private static final String PASSWORD_RECOVERY_VERIFIED_PREFIX = "password-recovery:verified:";
  private static final String PASSWORD_RECOVERY_RESEND_COOLDOWN_PREFIX =
      "password-recovery:resend-cooldown:";

  public String generatePasswordRecoveryOtpCacheKey(String sessionReference) {
    return PASSWORD_RECOVERY_OTP_PREFIX + sessionReference;
  }

  public String generatePasswordRecoverySessionCacheKey(String sessionReference) {
    return PASSWORD_RECOVERY_SESSION_PREFIX + sessionReference;
  }

  public String generatePasswordRecoveryVerifiedCacheKey(String sessionReference) {
    return PASSWORD_RECOVERY_VERIFIED_PREFIX + sessionReference;
  }

  public String generatePasswordRecoveryResendCooldownCacheKey(String sessionReference) {
    return PASSWORD_RECOVERY_RESEND_COOLDOWN_PREFIX + sessionReference;
  }

  public String formatLoginTime(OffsetDateTime dateTime) {
    return dateTime.format(
        DateTimeFormatter.ofPattern("MMMM d, yyyy 'at' h:mm a 'WAT'", Locale.ENGLISH));
  }

  public String buildDeviceInfoString(DeviceInfo deviceInfo) {
    if (deviceInfo.getBrowserName() != null && !deviceInfo.getBrowserName().isBlank()) {
      return deviceInfo.getBrowserName()
          + " "
          + deviceInfo.getBrowserVersion()
          + " on "
          + deviceInfo.getOsName();
    }
    return deviceInfo.getDeviceType()
        + " ("
        + deviceInfo.getOsName()
        + " "
        + deviceInfo.getOsVersion()
        + ")";
  }
}

package com.fundquest.digitalbanking.util;

import com.fundquest.digitalbanking.common.constant.AppConstants;
import com.fundquest.digitalbanking.models.enumeration.IdentityType;
import lombok.experimental.UtilityClass;

@UtilityClass
public class RegistrationHelper {

  /** Normalizes phone number to +234 format */
  public String normalizePhoneNumber(String phoneNumber) {
    if (phoneNumber == null || phoneNumber.isBlank()) {
      return null;
    }

    // Remove spaces, dashes, parentheses
    String normalized = phoneNumber.replaceAll("[\\s\\-()]", "");

    // Handle different formats
    if (normalized.startsWith("0")) {
      // 0801234567 -> +2348012345678
      normalized = AppConstants.PHONE_NUMBER_PREFIX + normalized.substring(1);
    } else if (normalized.startsWith("234")) {
      // 2348012345678 -> +2348012345678
      normalized = "+" + normalized;
    } else if (!normalized.startsWith("+234")) {
      // 8012345678 -> +2348012345678
      normalized = AppConstants.PHONE_NUMBER_PREFIX + normalized;
    }

    return normalized;
  }

  /** Masks phone number for display (shows last 4 digits) */
  public String maskPhoneNumber(String phoneNumber) {
    if (phoneNumber == null || phoneNumber.length() < 4) {
      return phoneNumber;
    }

    int visibleDigits = 4;
    int maskLength = phoneNumber.length() - visibleDigits;

    return "*".repeat(maskLength) + phoneNumber.substring(maskLength);
  }

  /** Masks email for display: e.g. test@gmail.com → t***t@gmail.com */
  public String maskEmail(String email) {
    if (email == null || !email.contains("@")) {
      return email;
    }
    String[] parts = email.split("@", 2);
    String local = parts[0];
    String domain = parts[1];
    if (local.length() <= 2) {
      return local.charAt(0) + "***@" + domain;
    }
    return local.charAt(0) + "***" + local.charAt(local.length() - 1) + "@" + domain;
  }

  public boolean isValidPhoneNumber(String phoneNumber) {
    if (phoneNumber == null) {
      return false;
    }

    String normalized = normalizePhoneNumber(phoneNumber);
    return normalized.matches(AppConstants.PHONE_NUMBER_REGEX);
  }

  public String generateOtpCacheKey(String sessionReference) {
    return AppConstants.OTP_CACHE_PREFIX + sessionReference;
  }

  public String generateBvnDataCacheKey(String sessionReference) {
    return AppConstants.BVN_DATA_CACHE_PREFIX + sessionReference;
  }

  public static String generateIdentityDataCacheKey(
      String sessionReference, IdentityType identityType) {
    return "registration:identity:" + identityType.name() + ":" + sessionReference;
  }
}

package com.fundquest.digitalbanking.util;

public class LoginIdentifierUtil {

  private static final String EMAIL_REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";
  private static final String PHONE_PREFIX = "+234";
  private static final int PHONE_LENGTH = 14; // +234XXXXXXXXXX
  private static final int ACCOUNT_NUMBER_LENGTH = 10;

  public enum IdentifierType {
    EMAIL,
    PHONE_NUMBER,
    ACCOUNT_NUMBER
  }

  public static IdentifierType detect(String identifier) {
    if (identifier == null) return null;
    String trimmed = identifier.trim();
    if (trimmed.contains("@")) return IdentifierType.EMAIL;
    if (trimmed.startsWith(PHONE_PREFIX)) return IdentifierType.PHONE_NUMBER;
    return IdentifierType.ACCOUNT_NUMBER;
  }

  public static String validate(String identifier) {
    if (identifier == null || identifier.isBlank()) {
      return "Identifier is required";
    }
    String trimmed = identifier.trim();
    IdentifierType type = detect(trimmed);

    return switch (type) {
      case EMAIL -> trimmed.matches(EMAIL_REGEX) ? null : "Invalid email address format";
      case PHONE_NUMBER ->
          trimmed.length() == PHONE_LENGTH && trimmed.matches("^\\+234[0-9]{10}$")
              ? null
              : "Invalid Nigerian phone number format. Expected +234XXXXXXXXXX";
      case ACCOUNT_NUMBER ->
          trimmed.length() == ACCOUNT_NUMBER_LENGTH && trimmed.matches("^[0-9]{10}$")
              ? null
              : "Invalid account number. Must be 10 digits";
    };
  }

  private LoginIdentifierUtil() {}
}

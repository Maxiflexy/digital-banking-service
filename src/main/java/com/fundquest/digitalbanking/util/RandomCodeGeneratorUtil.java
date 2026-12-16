package com.fundquest.digitalbanking.util;

import com.fundquest.digitalbanking.models.enumeration.OtpFormat;
import java.security.SecureRandom;
import lombok.experimental.UtilityClass;

@UtilityClass
public class RandomCodeGeneratorUtil {

  private static final SecureRandom secureRandom = new SecureRandom();

  public String generateCode(int length, OtpFormat format) {
    String charPool =
        switch (format) {
          case NUMERIC -> "0123456789";
          case ALPHABET -> "ABCDEFGHJKLMNOPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz";
          case ALPHA_NUMERIC -> "ABCDEFGHJKLMNOPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz0123456789@$&#";
          case ALPHA_NUMERIC_NO_SYMBOL ->
              "ABCDEFGHJKLMNOPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz0123456789";
          default -> "ABCDEFGHJKLMNOPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz0123456789@$&£#";
        };

    StringBuilder otp = new StringBuilder(length);
    for (int i = 0; i < length; i++) {
      otp.append(charPool.charAt(secureRandom.nextInt(charPool.length())));
    }
    return otp.toString();
  }
}

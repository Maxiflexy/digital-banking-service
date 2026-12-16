package com.fundquest.digitalbanking.util;

import java.time.LocalDate;

public class DateUtil {

  private DateUtil() {}

  /** Parses a CBA date string that may arrive as "yyyy-MM-dd" or "yyyy-MM-dd HH:mm:ss". */
  public static LocalDate parseCbaDate(String dateStr) {
    if (dateStr == null || dateStr.isBlank()) return null;
    return LocalDate.parse(dateStr.length() > 10 ? dateStr.substring(0, 10) : dateStr);
  }
}

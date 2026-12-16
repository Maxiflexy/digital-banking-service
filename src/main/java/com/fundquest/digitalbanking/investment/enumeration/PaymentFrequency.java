package com.fundquest.digitalbanking.investment.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PaymentFrequency {
  MONTHLY("Monthly", "Interest credited every month", 1),
  BI_MONTHLY("Bi-Monthly", "Interest credited every 2 months", 2),
  QUARTERLY("Quarterly", "Interest credited every 3 months", 3),
  THRICE_YEARLY("Thrice Yearly", "Interest credited every 4 months", 4),
  SEMI_ANNUALLY("Semi-Annually", "Interest credited every 6 months", 6),
  YEARLY("Yearly", "Interest credited every 12 months", 12);

  private final String label;
  private final String description;
  private final int intervalMonths;
}

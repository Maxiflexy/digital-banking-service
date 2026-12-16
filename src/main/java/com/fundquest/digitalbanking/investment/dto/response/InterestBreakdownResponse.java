package com.fundquest.digitalbanking.investment.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class InterestBreakdownResponse {
  String investmentId;
  List<AccrualEntry> entries;
  BigDecimal totalNetInterest;

  @Value
  @Builder
  public static class AccrualEntry {
    LocalDate date;
    BigDecimal dailyInterest;
    BigDecimal taxDeducted;
    BigDecimal netDailyInterest;
    BigDecimal runningTotal;
  }
}

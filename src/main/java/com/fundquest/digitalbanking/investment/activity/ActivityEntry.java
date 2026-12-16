package com.fundquest.digitalbanking.investment.activity;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ActivityEntry {
  LocalDate date;
  ActivityType type;
  BigDecimal amount;
  BigDecimal balanceAfter;
  String status;
  String reference;
  String description;
}

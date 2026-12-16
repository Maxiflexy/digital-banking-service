package com.fundquest.digitalbanking.notification;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class StatementTransactionPayload {
  String transactionId;
  String description;
  String type;
  String transactionDate;
  String postingTime;
  BigDecimal creditAmount;
  BigDecimal debitAmount;
  BigDecimal balance;
}

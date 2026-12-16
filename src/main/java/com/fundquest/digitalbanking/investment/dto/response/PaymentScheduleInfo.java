package com.fundquest.digitalbanking.investment.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PaymentScheduleInfo {
  int totalPayments;
  int paymentsCompleted;
  int paymentsRemaining;
  int paymentIntervalDays;
  BigDecimal estimatedPaymentAmount;
  LocalDate nextPaymentDate;
}

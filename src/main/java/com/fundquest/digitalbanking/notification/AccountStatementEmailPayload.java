package com.fundquest.digitalbanking.notification;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AccountStatementEmailPayload {
  String recipient;
  String accountHolderName;
  String accountNumber;
  String statementReference;
  String fromDate;
  String toDate;
  String addressLine1;
  String addressLine2;
  BigDecimal currentBalance;
  BigDecimal ledgerBalance;
  BigDecimal totalCredit;
  BigDecimal totalDebit;
  BigDecimal openingBalance;
  BigDecimal closingBalance;
  List<StatementTransactionPayload> transactions;
}

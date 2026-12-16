package com.fundquest.digitalbanking.account.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AccountClosureResponse {
  private String accountNumber;
  private String accountName;
  private String accountType;
  private String requestedAt;
}

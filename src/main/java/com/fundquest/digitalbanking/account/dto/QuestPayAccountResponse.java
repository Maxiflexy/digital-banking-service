package com.fundquest.digitalbanking.account.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QuestPayAccountResponse {
  private String accountName;
  private String accountType;
}

package com.fundquest.digitalbanking.account.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class QuestPayAccountRequest {

  @NotBlank(message = "Pin auth token is required")
  private String pinAuthToken;
}

package com.fundquest.digitalbanking.account.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;

@Data
public class GoalVestProtectionUpdateRequest {

  @NotNull(message = "accountProtection is required") private Boolean accountProtection;

  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate protectionStartDate;

  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate protectionEndDate;

  @Size(max = 255, message = "Reason must not exceed 255 characters")
  private String reason;

  @NotBlank(message = "Pin auth token is required")
  private String pinAuthToken;
}

package com.fundquest.digitalbanking.account.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;

@Data
public class GoalVestAccountRequest {

  @Size(max = 255, message = "Purpose must not exceed 255 characters")
  private String purpose;

  private boolean accountProtection;

  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate protectionStartDate;

  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate protectionEndDate;

  @NotBlank(message = "Pin auth token is required")
  private String pinAuthToken;
}

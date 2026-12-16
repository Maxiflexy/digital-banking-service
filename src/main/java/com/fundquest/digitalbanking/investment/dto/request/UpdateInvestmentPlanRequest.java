package com.fundquest.digitalbanking.investment.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateInvestmentPlanRequest {

  @Size(max = 100, message = "Plan name must not exceed 100 characters")
  private String planName;

  @Size(max = 10, message = "Emoji must not exceed 10 characters")
  private String emoji;

  @Size(max = 7, message = "Color must not exceed 7 characters")
  private String color;
}

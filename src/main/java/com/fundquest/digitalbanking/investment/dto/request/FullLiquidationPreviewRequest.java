package com.fundquest.digitalbanking.investment.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FullLiquidationPreviewRequest {

  @NotBlank(message = "Investment ID is required")
  private String investmentId;
}

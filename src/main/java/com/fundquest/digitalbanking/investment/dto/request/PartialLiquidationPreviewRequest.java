package com.fundquest.digitalbanking.investment.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class PartialLiquidationPreviewRequest {

  @NotBlank(message = "Investment ID is required")
  private String investmentId;

  @NotNull(message = "Liquidation amount is required") @DecimalMin(value = "0.01", message = "Liquidation amount must be greater than zero")
  private BigDecimal liquidationAmount;

  @Min(value = 1, message = "Tenor days must be at least 1")
  private Integer tenorDays;
}

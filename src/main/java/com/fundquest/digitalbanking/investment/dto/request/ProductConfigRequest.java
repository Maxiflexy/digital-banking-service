package com.fundquest.digitalbanking.investment.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class ProductConfigRequest {

  @NotBlank private String mmDealId;

  @NotBlank private String productName;

  @NotBlank private String pccode;

  @NotNull @DecimalMin("0.01")
  private BigDecimal interestRate;

  @NotNull @DecimalMin("0.00")
  private BigDecimal withholdingTaxRate;

  @NotNull @DecimalMin("0.01")
  private BigDecimal minAmount;

  private BigDecimal maxAmount;

  @NotNull @Min(1)
  private Integer minTenorDays;

  @NotNull @Min(1)
  private Integer maxTenorDays;

  @NotNull private Boolean isActive;
}

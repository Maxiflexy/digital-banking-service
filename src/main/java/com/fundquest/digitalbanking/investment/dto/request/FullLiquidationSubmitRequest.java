package com.fundquest.digitalbanking.investment.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FullLiquidationSubmitRequest {

  @NotBlank(message = "Investment ID is required")
  private String investmentId;

  @NotBlank(message = "Reference token is required")
  private String referenceToken;

  @NotBlank(message = "Pin auth token is required")
  private String pinAuthToken;
}

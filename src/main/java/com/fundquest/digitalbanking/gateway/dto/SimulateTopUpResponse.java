package com.fundquest.digitalbanking.gateway.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimulateTopUpResponse {

  private String status;
  private String message;
  private Data data;

  @lombok.Data
  @NoArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Data {
    private BigDecimal currentPrincipal;
    private BigDecimal newPrincipal;
    private BigDecimal newProjectedGrossInterest;
    private BigDecimal newProjectedNetInterest;
    private BigDecimal newMaturityAmount;
    private String maturityDate;
  }
}

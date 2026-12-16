package com.fundquest.digitalbanking.gateway.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class MoneyMarketDealResponse {
  private String status;
  private String message;
  private DealData data;

  @Data
  @NoArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class DealData {
    private String dealId;
    private String investmentId;
    private String transactionReference;
    private String coreBankingRef;
    private String dealStatus;
    private BigDecimal principalAmount;
    private BigDecimal interestRate;
    private Integer tenor;
    private String effectiveDate;
    private String maturityDate;
    private BigDecimal grossInterestAmount;
    private BigDecimal withholdingTaxAmount;
    private BigDecimal netInterestAmount;
    private BigDecimal maturityAmount;
  }
}

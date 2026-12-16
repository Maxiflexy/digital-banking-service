package com.fundquest.digitalbanking.gateway.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomerInvestmentsResponse {

  private String status;
  private String message;
  private Data data;

  @lombok.Data
  @NoArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Data {
    private List<DealEntry> deals;
    private Summary summary;
    private Pagination pagination;
  }

  @lombok.Data
  @NoArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class DealEntry {
    private String dealId;
    private String productName;
    private String productCode;
    private BigDecimal principalAmount;
    private BigDecimal interestRate;
    private Integer tenor;
    private String effectiveDate;
    private String maturityDate;
    private String ref;
    private String batchRef;
    private BigDecimal interestAmount;
    private BigDecimal maturityAmount;
    private String dealStatus;
    private BigDecimal totalInterestAccrued;
  }

  @lombok.Data
  @NoArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Summary {
    private Integer totalDeals;
    private Integer activeDeals;
    private BigDecimal totalPrincipal;
    private BigDecimal totalGrossInterestAmount;
    private BigDecimal totalMaturityAmount;
    private BigDecimal totalInterestAmount;
  }

  @lombok.Data
  @NoArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Pagination {
    private Integer page;
    private Integer size;
    private Integer totalPages;
    private Integer totalRecords;
  }
}

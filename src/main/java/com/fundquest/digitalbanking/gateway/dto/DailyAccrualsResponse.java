package com.fundquest.digitalbanking.gateway.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DailyAccrualsResponse {

  private String status;
  private String message;
  private Data data;

  @lombok.Data
  @NoArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Data {
    private String dealId;
    private BigDecimal runningNetTotal;
    private Integer totalRecords;
    private Integer pageNumber;
    private Integer pageSize;
    private List<AccrualEntry> entries;
  }

  @lombok.Data
  @NoArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class AccrualEntry {
    private String date;
    private BigDecimal dailyGrossInterest;
    private BigDecimal whtDeducted;
    private BigDecimal dailyNetInterest;
    private BigDecimal runningNetTotal;
  }
}

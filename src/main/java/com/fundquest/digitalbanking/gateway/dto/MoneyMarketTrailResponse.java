package com.fundquest.digitalbanking.gateway.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class MoneyMarketTrailResponse {
  private String status;
  private String message;
  private List<TrailEntry> data;

  @Data
  @NoArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class TrailEntry {
    private String dealId;
    private String cpId;
    private BigDecimal amount;
    private Integer tenureDays;
    private String dealStatus;
    private Boolean approveDeal;
    private Boolean disapproveDeal;
    private String startDate;
    private String maturityDate;
  }
}

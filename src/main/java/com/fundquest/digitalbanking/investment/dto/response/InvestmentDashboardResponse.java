package com.fundquest.digitalbanking.investment.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class InvestmentDashboardResponse {
  long totalInvestments;
  long activeInvestments;
  BigDecimal totalPrincipal;
  BigDecimal totalAccruedInterest;
  BigDecimal totalUpfrontInterestPaid;
  PagedList activeDeals;
  PagedList liquidatedDeals;

  @Value
  @Builder
  public static class PagedList {
    List<InvestmentSummaryResponse> items;
    int page;
    int size;
    int totalPages;
    int totalRecords;
  }
}

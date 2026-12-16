package com.fundquest.digitalbanking.investment.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class InvestmentChartResponse {
  String investmentId;
  String month;
  List<ChartPoint> points;

  @Value
  @Builder
  public static class ChartPoint {
    LocalDate date;
    BigDecimal runningTotal;
  }
}

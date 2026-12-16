package com.fundquest.digitalbanking.investment.dto.response;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TenorOptionResponse {

  private String label;
  private BigDecimal interestRate;
}

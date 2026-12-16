package com.fundquest.digitalbanking.investment.dto;

import java.math.BigDecimal;
import lombok.Value;

@Value
public class InvestmentProjections {
  BigDecimal grossInterest;
  BigDecimal taxDeducted;
  BigDecimal netInterest;
}

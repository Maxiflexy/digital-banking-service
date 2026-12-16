package com.fundquest.digitalbanking.investment.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.INVALID_REQUEST;

import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.investment.dto.InvestmentProjections;
import com.fundquest.digitalbanking.investment.entity.FixedDepositProductConfig;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class InvestmentCalculator {

  private static final BigDecimal DAYS_IN_YEAR = new BigDecimal("365");
  private static final BigDecimal HUNDRED = new BigDecimal("100");

  public InvestmentProjections compute(
      BigDecimal principal, int tenorDays, FixedDepositProductConfig config) {
    // Single division avoids precision loss from rate/100/365 then *365
    BigDecimal gross =
        principal
            .multiply(config.getInterestRate())
            .multiply(new BigDecimal(tenorDays))
            .divide(HUNDRED.multiply(DAYS_IN_YEAR), 4, RoundingMode.HALF_UP);

    BigDecimal tax =
        gross.multiply(config.getWithholdingTaxRate()).divide(HUNDRED, 4, RoundingMode.HALF_UP);

    BigDecimal net = gross.subtract(tax).setScale(4, RoundingMode.HALF_UP);
    return new InvestmentProjections(gross, tax, net);
  }

  public void validateAmount(BigDecimal amount, FixedDepositProductConfig config) {
    if (amount.compareTo(config.getMinAmount()) < 0) {
      throw new BadRequestException(
          "Minimum investment amount is " + config.getMinAmount().toPlainString(), INVALID_REQUEST);
    }
    if (config.getMaxAmount() != null && amount.compareTo(config.getMaxAmount()) > 0) {
      throw new BadRequestException(
          "Maximum investment amount is " + config.getMaxAmount().toPlainString(), INVALID_REQUEST);
    }
  }
}

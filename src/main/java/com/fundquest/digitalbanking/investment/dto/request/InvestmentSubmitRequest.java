package com.fundquest.digitalbanking.investment.dto.request;

import com.fundquest.digitalbanking.investment.enumeration.ContributionFrequency;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentProductType;
import com.fundquest.digitalbanking.investment.enumeration.PaymentFrequency;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class InvestmentSubmitRequest {

  @NotNull(message = "Amount is required") @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
  private BigDecimal amount;

  @NotNull(message = "Tenor days is required") private Integer tenorDays;

  @NotBlank(message = "Plan name is required")
  @Size(max = 100, message = "Plan name must not exceed 100 characters")
  private String planName;

  private Boolean autoRollover;

  @NotNull(message = "Product type is required") private InvestmentProductType productType;

  private Boolean upfrontPayment;

  private PaymentFrequency paymentFrequency;

  @NotBlank(message = "Effective date is required")
  private String effectiveDate;

  @NotBlank(message = "Reference token is required")
  private String referenceToken;

  @NotBlank(message = "Pin auth token is required")
  private String pinAuthToken;

  private BigDecimal maturityAmount;

  private BigDecimal grossInterestAmount;

  private String maturityDate;

  private BigDecimal withholdingTaxAmount;

  private BigDecimal discount;

  private BigDecimal effectiveYield;

  private BigDecimal contributionAmount;

  private BigDecimal targetAmount;

  private ContributionFrequency contributionFrequency;

  private LocalDate startDate;
}

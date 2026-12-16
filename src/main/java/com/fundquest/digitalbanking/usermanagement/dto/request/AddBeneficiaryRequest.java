package com.fundquest.digitalbanking.usermanagement.dto.request;

import com.fundquest.digitalbanking.models.enumeration.BeneficiaryProductType;
import com.fundquest.digitalbanking.models.enumeration.Currency;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddBeneficiaryRequest {

  @NotBlank(message = "Account number is required")
  private String accountNumber;

  @NotBlank(message = "Account name is required")
  private String accountName;

  private BeneficiaryProductType productType;

  private Currency currency;

  private String bankName;
}

package com.fundquest.digitalbanking.usermanagement.dto.response;

import com.fundquest.digitalbanking.models.enumeration.BeneficiaryProductType;
import com.fundquest.digitalbanking.models.enumeration.Currency;
import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BeneficiaryResponse {

  private String id;
  private String accountNumber;
  private String accountName;
  private BeneficiaryProductType productType;
  private Currency currency;
  private String bankName;
  private Boolean favourite;
  private OffsetDateTime createdAt;
  private OffsetDateTime updatedAt;
}

package com.fundquest.digitalbanking.investment.dto.request;

import com.fundquest.digitalbanking.investment.enumeration.LiquidationRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class LiquidationOutcomeRequest {

  @Schema(
      description =
          "APPROVED once the CBA call succeeds, REJECTED if backoffice declines the request,"
              + " FAILED if the CBA call fails")
  @NotNull private LiquidationRequestStatus status;

  @Schema(description = "Why the request was rejected or failed")
  @Size(max = 500)
  private String reason;

  @Size(max = 200)
  private String transactionReference;

  @Schema(description = "Required for an approved partial liquidation")
  @PositiveOrZero
  private BigDecimal remainingPrincipal;

  @Schema(description = "Partial liquidation only")
  private BigDecimal fees;

  @Schema(description = "Partial liquidation only")
  private BigDecimal withholdingTax;

  @Schema(description = "Required for an approved full liquidation (CBA data.maturityAmount)")
  @PositiveOrZero
  private BigDecimal netPayout;
}

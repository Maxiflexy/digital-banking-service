package com.fundquest.digitalbanking.vas.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FrequentVasItem {

  /** Phone number (airtime/data), meter number (electricity), or relevant customer ID. */
  private String customerId;

  private String billerGroupSlug;
  private String billerSlug;

  /** Display name of the biller (e.g. "MTN Nigeria", "IKEDC"). */
  private String billerName;

  /** Number of successful transactions to this recipient/biller combination. */
  private long count;
}

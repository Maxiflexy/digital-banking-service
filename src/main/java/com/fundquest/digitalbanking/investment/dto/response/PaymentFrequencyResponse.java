package com.fundquest.digitalbanking.investment.dto.response;

import com.fundquest.digitalbanking.investment.enumeration.PaymentFrequency;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PaymentFrequencyResponse {
  PaymentFrequency value;
  String label;
  String description;
}

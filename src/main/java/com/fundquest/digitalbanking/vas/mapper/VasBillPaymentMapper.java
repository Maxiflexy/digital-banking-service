package com.fundquest.digitalbanking.vas.mapper;

import com.fundquest.digitalbanking.gateway.dto.BillPaymentDebitRequest;
import com.fundquest.digitalbanking.vas.dto.request.VasPayRequest;
import org.springframework.stereotype.Component;

@Component
public class VasBillPaymentMapper {

  public BillPaymentDebitRequest toDebitRequest(
      VasPayRequest request,
      String accountNumber,
      String paymentReference,
      String billerGroupSlug,
      String billerName) {

    String narration =
        String.format(
            "VAS %s - %s",
            billerName != null ? billerName : billerGroupSlug, request.getCustomerId());

    return BillPaymentDebitRequest.builder()
        .accountNumber(accountNumber)
        .amount(request.getAmount())
        .paymentReference(paymentReference)
        .narration(narration)
        .billerGroupSlug(billerGroupSlug)
        .packageSlug(request.getPackageSlug())
        .build();
  }
}

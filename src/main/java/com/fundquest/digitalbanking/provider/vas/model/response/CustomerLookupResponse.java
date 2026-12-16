package com.fundquest.digitalbanking.provider.vas.model.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerLookupResponse {

  private String billerName;
  private CustomerInfo customer;
  private boolean paid;
  private String orderId;
  private String statusCode;
  private BigDecimal minPayableAmount;
  private String customerMessage;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class CustomerInfo {
    private String firstName;
    private String lastName;
    private String customerName;
    private String accountNumber;
    private String customerType;
    private BigDecimal arrearsBalance;
    private String address;
    private String phoneNumber;
    private String emailAddress;
  }
}

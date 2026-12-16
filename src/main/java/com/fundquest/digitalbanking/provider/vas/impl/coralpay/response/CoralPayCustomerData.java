package com.fundquest.digitalbanking.provider.vas.impl.coralpay.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoralPayCustomerData {

  private String billerName;
  private Customer customer;
  private boolean paid;
  private String orderId;
  private String statusCode;
  private BigDecimal minPayableAmount;
  private String customerMessage;

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Customer {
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

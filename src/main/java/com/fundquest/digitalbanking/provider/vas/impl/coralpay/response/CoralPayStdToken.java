package com.fundquest.digitalbanking.provider.vas.impl.coralpay.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoralPayStdToken {

  private String amount;
  private String receiptNumber;
  private String tariff;
  private String tax;
  private String units;
  private String unitsType;
  private String value;
  private String description;
}

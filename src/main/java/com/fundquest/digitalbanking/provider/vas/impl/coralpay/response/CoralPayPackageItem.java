package com.fundquest.digitalbanking.provider.vas.impl.coralpay.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoralPayPackageItem {

  private Long id;
  private String name;
  private String slug;
  private BigDecimal amount;
  private Long billerId;
}

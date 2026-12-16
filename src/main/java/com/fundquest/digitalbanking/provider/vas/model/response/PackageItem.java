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
public class PackageItem {

  private Long id;
  private String name;
  private String slug;
  private BigDecimal amount;
  private Long billerId;
}

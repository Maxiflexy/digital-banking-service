package com.fundquest.digitalbanking.provider.vas.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillerGroupItem {

  private Long id;
  private String name;
  private String slug;
}

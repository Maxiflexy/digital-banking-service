package com.fundquest.digitalbanking.provider.vas.impl.coralpay.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoralPayBillerItem {

  private Long id;
  private String name;
  private String slug;
  private Long groupId;
  private boolean skipValidation;
}

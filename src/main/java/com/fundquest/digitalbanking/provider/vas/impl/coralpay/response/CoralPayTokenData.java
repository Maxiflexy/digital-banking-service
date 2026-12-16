package com.fundquest.digitalbanking.provider.vas.impl.coralpay.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoralPayTokenData {

  private CoralPayStdToken stdToken;
  private String resetToken;
  private String configureToken;
  private String kct1;
  private String kct2;
}

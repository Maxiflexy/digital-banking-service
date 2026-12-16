package com.fundquest.digitalbanking.identityverification.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InternalReverseGeocodeResponse {
  private Boolean success;
  private String message;
  private GeocodeData data;

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class GeocodeData {
    private String formattedAddress;
  }
}

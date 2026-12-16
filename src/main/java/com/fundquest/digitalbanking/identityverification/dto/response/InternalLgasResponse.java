package com.fundquest.digitalbanking.identityverification.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InternalLgasResponse {
  private Boolean success;
  private String message;
  private LgasData data;

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class LgasData {
    private String state;
    private List<String> lgas;
  }
}

package com.fundquest.digitalbanking.identityverification.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InternalStatesResponse {
  private Boolean success;
  private String message;
  private StatesData data;

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class StatesData {
    private List<String> states;
  }
}

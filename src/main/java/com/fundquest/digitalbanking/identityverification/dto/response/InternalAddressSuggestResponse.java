package com.fundquest.digitalbanking.identityverification.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InternalAddressSuggestResponse {
  private Boolean success;
  private String message;
  private SuggestData data;

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class SuggestData {
    private List<Suggestion> suggestions;
  }

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Suggestion {
    private String placeId;
    private String mainText;
    private String secondaryText;
    private String fullText;
  }
}

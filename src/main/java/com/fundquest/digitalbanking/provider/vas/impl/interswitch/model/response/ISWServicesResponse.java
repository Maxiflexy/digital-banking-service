package com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ISWServicesResponse {

  @JsonProperty("BillerList")
  private BillerListWrapper billerList;

  @JsonProperty("ResponseCode")
  private String responseCode;

  @JsonProperty("ResponseCodeGrouping")
  private String responseCodeGrouping;

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class BillerListWrapper {

    @JsonProperty("Category")
    private List<CategoryWrapper> category;
  }

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class CategoryWrapper {

    @JsonProperty("Id")
    private Long id;

    @JsonProperty("Billers")
    private List<ISWBillerItem> billers;
  }
}

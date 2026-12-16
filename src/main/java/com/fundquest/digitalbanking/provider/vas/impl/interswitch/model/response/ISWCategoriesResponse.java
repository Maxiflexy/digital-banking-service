package com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ISWCategoriesResponse {

  @JsonProperty("BillerCategories")
  private List<ISWCategoryItem> billerCategories;

  @JsonProperty("ResponseCode")
  private String responseCode;

  @JsonProperty("ResponseCodeGrouping")
  private String responseCodeGrouping;
}

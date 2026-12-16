package com.fundquest.digitalbanking.provider.vas.impl.interswitch.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ISWBillerItem {

  @JsonProperty("Id")
  private Long id;

  @JsonProperty("Name")
  private String name;

  @JsonProperty("ShortName")
  private String shortName;

  @JsonProperty("QuickTellerSiteUrlName")
  private String quickTellerSiteUrlName;

  @JsonProperty("CategoryId")
  private Long categoryId;

  @JsonProperty("PageFlowInfo")
  private ISWPageFlowInfo pageFlowInfo;
}

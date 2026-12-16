package com.fundquest.digitalbanking.provider.vas.model.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PackagesRequest {

  private Long billerId;
  private String billerSlug;
}

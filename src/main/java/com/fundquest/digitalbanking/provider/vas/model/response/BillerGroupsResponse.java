package com.fundquest.digitalbanking.provider.vas.model.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillerGroupsResponse {

  private List<BillerGroupItem> groups;
}

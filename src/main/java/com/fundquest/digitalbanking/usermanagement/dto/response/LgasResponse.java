package com.fundquest.digitalbanking.usermanagement.dto.response;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LgasResponse {
  private String state;
  private List<String> lgas;
}

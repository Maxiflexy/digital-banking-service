package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddressSuggestRequest {

  @NotBlank(message = "Input is required")
  private String input;
}

package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApplyPhoneChangeRequest {
  @NotBlank private String newPhoneNumber;
}

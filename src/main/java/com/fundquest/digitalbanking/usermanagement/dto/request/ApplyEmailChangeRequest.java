package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApplyEmailChangeRequest {
  @NotBlank @Email private String newEmail;
}

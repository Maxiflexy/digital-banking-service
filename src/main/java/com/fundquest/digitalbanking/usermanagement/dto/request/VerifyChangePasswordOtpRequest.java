package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyChangePasswordOtpRequest {

  @NotBlank private String sessionReference;

  @NotBlank private String otp;
}

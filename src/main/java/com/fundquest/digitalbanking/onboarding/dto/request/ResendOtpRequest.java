package com.fundquest.digitalbanking.onboarding.dto.request;

import com.fundquest.digitalbanking.models.enumeration.OtpDeliveryMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResendOtpRequest {

  @NotBlank(message = "Session reference is required")
  private String sessionReference;

  @NotNull(message = "Delivery method is required - SMS, WHATSAPP, VOICE_CALL") private OtpDeliveryMethod deliveryMethod;
}

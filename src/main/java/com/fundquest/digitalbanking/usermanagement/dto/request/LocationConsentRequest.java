package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LocationConsentRequest {

  @NotNull(message = "granted field is required") private Boolean granted;
}

package com.fundquest.digitalbanking.usermanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NotificationPreferencesRequest {

  @NotNull private Boolean smsAlert;

  @NotNull private Boolean emailAlert;
}

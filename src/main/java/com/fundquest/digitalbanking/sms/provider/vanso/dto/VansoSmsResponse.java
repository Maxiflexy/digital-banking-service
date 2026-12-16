package com.fundquest.digitalbanking.sms.provider.vanso.dto;

import lombok.Data;

@Data
public class VansoSmsResponse {

  private int errorCode;
  private String errorMessage;
  private String destination;
  private String ticketId;
  private String status;

  public boolean isSuccess() {
    return errorCode == 0 && "ACCEPTED".equalsIgnoreCase(status);
  }
}

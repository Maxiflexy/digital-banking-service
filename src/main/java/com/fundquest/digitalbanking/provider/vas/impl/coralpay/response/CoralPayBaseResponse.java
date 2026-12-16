package com.fundquest.digitalbanking.provider.vas.impl.coralpay.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoralPayBaseResponse<T> {

  private boolean error;
  private String status;
  private String message;
  private String responseCode;
  private T responseData;

  public boolean isSuccess() {
    return !error && "00".equals(responseCode);
  }
}

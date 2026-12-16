package com.fundquest.digitalbanking.sms.provider.vanso.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VansoSmsRequest {

  private Account account;
  private Sms sms;

  @Data
  @Builder
  public static class Account {
    private String systemId;
    private String password;
  }

  @Data
  @Builder
  public static class Sms {
    private long dest;
    private String src;
    private String text;
  }
}

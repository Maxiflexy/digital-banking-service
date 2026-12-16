package com.fundquest.digitalbanking.sms.provider;

public interface SmsProvider {

  void send(String phoneNumber, String text);
}

package com.fundquest.digitalbanking.sms.service;

public interface SmsService {

  void sendOtp(String phoneNumber, String otp);
}

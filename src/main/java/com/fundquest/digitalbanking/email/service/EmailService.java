package com.fundquest.digitalbanking.email.service;

public interface EmailService {

  void sendVerifyOtp(String emailAddress, String otp);

  void sendLoginNotification(
      String emailAddress, String loginTime, String deviceInfo, String location);

  void sendGeneralWelcomeEmail(String emailAddress, String fullName, String loginLink);
}

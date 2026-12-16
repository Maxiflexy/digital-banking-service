package com.fundquest.digitalbanking.sms.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.SMS_OTP_TEXT;

import com.fundquest.digitalbanking.sms.provider.SmsProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SmsServiceImpl implements SmsService {

  private final SmsProvider smsProvider;

  @Value("${app.sms.disabled:false}")
  private boolean smsDisabled;

  @Override
  @Async("taskExecutor")
  public void sendOtp(String phoneNumber, String otp) {
    if (smsDisabled) {
      log.warn(
          "SMS sending is disabled (app.sms.disabled=true); skipped OTP SMS to {}. OTP: {}",
          phoneNumber,
          otp);
      return;
    }
    smsProvider.send(phoneNumber, String.format(SMS_OTP_TEXT, otp));
    log.info("OTP SMS dispatched to {}", phoneNumber);
  }
}

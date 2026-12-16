package com.fundquest.digitalbanking.sms.provider.vanso;

import com.fundquest.digitalbanking.sms.provider.SmsProvider;
import com.fundquest.digitalbanking.sms.provider.vanso.dto.VansoSmsRequest;
import com.fundquest.digitalbanking.sms.provider.vanso.dto.VansoSmsResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@ConditionalOnProperty(name = "app.sms.provider", havingValue = "vanso", matchIfMissing = true)
@Slf4j
public class VansoSmsProvider implements SmsProvider {

  private static final String SUBMIT_PATH = "/rest/sms/submit";

  private final WebClient webClient;
  private final String systemId;
  private final String password;
  private final String src;

  public VansoSmsProvider(
      WebClient.Builder webClientBuilder,
      @Value("${app.sms.vanso.url:https://sms.vanso.com}") String baseUrl,
      @Value("${app.sms.vanso.system-id:NG.100.0820}") String systemId,
      @Value("${app.sms.vanso.password:WQn0OkE1}") String password,
      @Value("${app.sms.vanso.src:FundQuest}") String src) {
    this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    this.systemId = systemId;
    this.password = password;
    this.src = src;
  }

  @Override
  public void send(String phoneNumber, String text) {
    long dest = parsePhoneNumber(phoneNumber);

    VansoSmsRequest request =
        VansoSmsRequest.builder()
            .account(
                VansoSmsRequest.Account.builder().systemId(systemId).password(password).build())
            .sms(VansoSmsRequest.Sms.builder().dest(dest).src(src).text(text).build())
            .build();

    webClient
        .post()
        .uri(SUBMIT_PATH)
        .bodyValue(request)
        .retrieve()
        .bodyToMono(VansoSmsResponse.class)
        .subscribe(
            response -> {
              if (response != null && response.isSuccess()) {
                log.info(
                    "SMS accepted by Vanso — dest: {}, ticketId: {}",
                    response.getDestination(),
                    response.getTicketId());
              } else {
                log.error(
                    "Vanso rejected SMS — dest: {}, errorCode: {}, errorMessage: {}",
                    phoneNumber,
                    response != null ? response.getErrorCode() : "null",
                    response != null ? response.getErrorMessage() : "null");
              }
            },
            error ->
                log.error(
                    "Failed to send SMS via Vanso to {}: {}", phoneNumber, error.getMessage()));
  }

  private long parsePhoneNumber(String phoneNumber) {
    String digits = phoneNumber.startsWith("+") ? phoneNumber.substring(1) : phoneNumber;
    return Long.parseLong(digits);
  }
}

package com.fundquest.digitalbanking.notification;

import com.fundquest.digitalbanking.email.service.EmailService;
import com.middleware.cba.client.generated.model.AccountStatementData;
import com.middleware.cba.client.generated.model.AccountStatementTransaction;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Component
public class NotificationServiceClient implements EmailService {

  private static final String EMAIL_ENDPOINT = "/api/v1/notifications/email";
  private static final String INVESTMENT_STATEMENT_ENDPOINT =
      "/api/v1/notifications/investment-statement";
  private static final String ACCOUNT_STATEMENT_ENDPOINT =
      "/api/v1/notifications/account-statement";

  private final WebClient webClient;
  private final String clientId;
  private final String clientSecret;

  public NotificationServiceClient(
      WebClient.Builder webClientBuilder,
      @Value("${notification-service.url}") String baseUrl,
      @Value("${notification-service.client-id}") String clientId,
      @Value("${notification-service.client-secret}") String clientSecret) {
    this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    this.clientId = clientId;
    this.clientSecret = clientSecret;
  }

  // ---- EmailService ----

  @Override
  public void sendVerifyOtp(String emailAddress, String otp) {
    sendEmail(
        emailAddress, "VERIFY_OTP", "FundQuest Account Verification Code", Map.of("otp", otp));
  }

  @Override
  public void sendLoginNotification(
      String emailAddress, String loginTime, String deviceInfo, String location) {
    sendEmail(
        emailAddress,
        "LOGIN_NOTIFICATION",
        "FundQuest Successful Login",
        Map.of("loginTime", loginTime, "deviceInfo", deviceInfo, "location", location));
  }

  @Override
  public void sendGeneralWelcomeEmail(String emailAddress, String fullName, String loginLink) {
    sendEmail(
        emailAddress,
        "GENERAL_WELCOME_EMAIL",
        "Welcome to FundQuest",
        Map.of("fullName", fullName, "loginLink", loginLink));
  }

  // ---- Account statement ----

  public void sendAccountStatement(
      String recipient, String addressLine1, String addressLine2, AccountStatementData data) {

    List<AccountStatementTransaction> rawTxns =
        data.getTransactions() != null ? data.getTransactions() : Collections.emptyList();

    List<StatementTransactionPayload> transactions =
        rawTxns.stream()
            .map(
                tx ->
                    StatementTransactionPayload.builder()
                        .transactionId(tx.getTransactionId())
                        .description(tx.getDescription())
                        .type(tx.getType())
                        .transactionDate(tx.getTransactionDate())
                        .postingTime(tx.getPostingTime())
                        .creditAmount(tx.getCreditAmount())
                        .debitAmount(tx.getDebitAmount())
                        .balance(tx.getBalance())
                        .build())
            .toList();

    AccountStatementEmailPayload payload =
        AccountStatementEmailPayload.builder()
            .recipient(recipient)
            .accountHolderName(data.getAccountName())
            .accountNumber(data.getAccountNumber())
            .statementReference(data.getStatementReference())
            .fromDate(data.getFromDate())
            .toDate(data.getToDate())
            .addressLine1(addressLine1)
            .addressLine2(addressLine2)
            .currentBalance(data.getCurrentBalance())
            .ledgerBalance(data.getLedgerBalance())
            .totalCredit(data.getTotalCredit())
            .totalDebit(data.getTotalDebit())
            .openingBalance(data.getOpeningBalance())
            .closingBalance(data.getClosingBalance())
            .transactions(transactions)
            .build();

    webClient
        .post()
        .uri(ACCOUNT_STATEMENT_ENDPOINT)
        .header("X-Client-Id", clientId)
        .header("X-Client-Secret", clientSecret)
        .bodyValue(payload)
        .retrieve()
        .toBodilessEntity()
        .subscribe(
            response -> log.info("Account statement notification queued for {}", recipient),
            error ->
                log.error(
                    "Failed to send account statement to {}: {}", recipient, error.getMessage()));
  }

  public void sendInvestmentStatement(InvestmentStatementEmailPayload payload) {
    webClient
        .post()
        .uri(INVESTMENT_STATEMENT_ENDPOINT)
        .header("X-Client-Id", clientId)
        .header("X-Client-Secret", clientSecret)
        .bodyValue(payload)
        .retrieve()
        .toBodilessEntity()
        .subscribe(
            response ->
                log.info("Investment statement notification queued for {}", payload.getRecipient()),
            error ->
                log.error(
                    "Failed to send investment statement to {}: {}",
                    payload.getRecipient(),
                    error.getMessage()));
  }

  // ---- internal ----

  private void sendEmail(
      String recipient, String messageType, String subject, Map<String, String> placeholders) {
    Map<String, Object> body =
        Map.of(
            "recipient", recipient,
            "subject", subject,
            "messageType", messageType,
            "placeholders", placeholders);

    webClient
        .post()
        .uri(EMAIL_ENDPOINT)
        .header("X-Client-Id", clientId)
        .header("X-Client-Secret", clientSecret)
        .bodyValue(body)
        .retrieve()
        .toBodilessEntity()
        .subscribe(
            response -> log.info("Email [{}] queued for {}", messageType, recipient),
            error ->
                log.error(
                    "Failed to send email [{}] to {}: {}",
                    messageType,
                    recipient,
                    error.getMessage()));
  }
}

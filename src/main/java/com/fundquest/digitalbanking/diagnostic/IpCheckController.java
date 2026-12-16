package com.fundquest.digitalbanking.diagnostic;

import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

@Hidden
@RestController
@RequestMapping("/api/v1/diagnostic")
@RequiredArgsConstructor
public class IpCheckController {

  private static final String IP_CHECK_BASE_URL =
      "https://nongermane-basilia-snouted.ngrok-free.dev";

  private final WebClient.Builder webClientBuilder;

  @GetMapping("/server-ip")
  public ResponseEntity<ApiResponseJson<IpCheckResponse>> getServerIp() {
    IpCheckResponse response =
        webClientBuilder
            .baseUrl(IP_CHECK_BASE_URL)
            .build()
            .get()
            .uri("/api/my-ip")
            .retrieve()
            .bodyToMono(IpCheckResponse.class)
            .block();

    return ResponseEntity.ok(new ApiResponseJson<>(response, "Server IP retrieved successfully"));
  }

  public record IpCheckResponse(String status, String ip, String message) {}
}

package com.fundquest.digitalbanking.config.systemconfig.controller;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.UNAUTHORIZED;

import com.fundquest.crypto.service.EncryptionKeyManager;
import com.fundquest.digitalbanking.common.constant.SystemConfigKeyConstant;
import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.config.systemconfig.contract.ConfigInitializer;
import com.fundquest.digitalbanking.util.ClientHelper;
import com.fundquest.jwt.service.JwtKeyManager;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/system-config")
@RequiredArgsConstructor
public class SystemConfigController {

  private final ConfigInitializer configInitializer;
  private final JwtKeyManager jwtKeyManager;
  private final EncryptionKeyManager encryptionKeyManager;

  @Value("${internal.auth.header-value:}")
  private String internalAuthHeaderValue;

  @GetMapping("/security")
  public ResponseEntity<ApiResponseJson<Map<String, String>>> getSecurityConfig(
      @RequestHeader(value = "X-Internal-Key", required = false) String internalAuthHeader) {

    if (StringUtils.isBlank(internalAuthHeaderValue)
        || !StringUtils.equals(internalAuthHeaderValue, internalAuthHeader)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(
              ClientHelper.buildResponse(
                  "Unauthorized internal request",
                  "Provided internal header is invalid",
                  null,
                  false,
                  UNAUTHORIZED));
    }

    Map<String, String> cache = configInitializer.configCache();
    Map<String, String> responseData = new HashMap<>();

    responseData.put(
        SystemConfigKeyConstant.FUNDQUEST_TOKEN_PUBLIC_KEY,
        Base64.getEncoder().encodeToString(jwtKeyManager.getPublicKey().getEncoded()));
    responseData.put(
        SystemConfigKeyConstant.FUNDQUEST_TOKEN_SECRET_KEY,
        Base64.getEncoder().encodeToString(jwtKeyManager.getPrivateKey().getEncoded()));
    responseData.put(
        SystemConfigKeyConstant.FUNDQUEST_ENCRYPTION_PUBLIC_KEY,
        encryptionKeyManager.getPublicKeyBase64());
    responseData.put(
        SystemConfigKeyConstant.FUNDQUEST_ENCRYPTION_PRIVATE_KEY,
        encryptionKeyManager.getPrivateKeyBase64());
    responseData.put(
        SystemConfigKeyConstant.FUNDQUEST_ENCRYPTION_DELIMITER,
        cache.getOrDefault(SystemConfigKeyConstant.FUNDQUEST_ENCRYPTION_DELIMITER, ""));
    responseData.put(
        SystemConfigKeyConstant.FUNDQUEST_ENCRYPTION_EXCLUDED_PATHS,
        cache.getOrDefault(SystemConfigKeyConstant.FUNDQUEST_ENCRYPTION_EXCLUDED_PATHS, ""));

    return ResponseEntity.ok(
        ClientHelper.buildResponse("Security config fetched successfully", "", responseData, true));
  }
}

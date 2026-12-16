package com.fundquest.digitalbanking.usermanagement.util;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fundquest.digitalbanking.exception.AddressVerificationException;
import com.fundquest.digitalbanking.identityverification.dto.response.BusinessDocumentVerificationData;
import com.fundquest.digitalbanking.identityverification.dto.response.UtilityBillVerificationData;
import com.fundquest.digitalbanking.models.entity.UserAddress;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AddressVerificationUtil {

  private final ObjectMapper objectMapper;

  public void validateUtilityBillAddress(JsonNode verificationResult, UserAddress userAddress) {
    UtilityBillVerificationData billData =
        objectMapper.convertValue(verificationResult, UtilityBillVerificationData.class);

    if (!"success".equalsIgnoreCase(billData.getStatus())) {
      throw new AddressVerificationException(
          MSG_ADDRESS_DOCUMENT_ANALYSIS_FAILED, ADDRESS_DOCUMENT_VERIFICATION_FAILED);
    }

    //    if (!Boolean.TRUE.equals(billData.getIsRecent())) {
    //      throw new AddressVerificationException(
    //          MSG_ADDRESS_DOCUMENT_NOT_RECENT, ADDRESS_DOCUMENT_EXPIRED);
    //    }

    boolean addressMatches =
        containsMatch(userAddress.getAddress(), billData.getStreet())
            || containsMatch(userAddress.getLandmark(), billData.getStreet());

    boolean cityMatches =
        isBlank(billData.getCity())
            || containsMatch(userAddress.getLga(), billData.getCity())
            || containsMatch(userAddress.getLandmark(), billData.getCity())
            || containsMatch(userAddress.getAddress(), billData.getCity());

    boolean stateMatches =
        isBlank(billData.getState()) || containsMatch(userAddress.getState(), billData.getState());

    if (!addressMatches || !cityMatches || !stateMatches) {
      log.warn(
          "Utility bill address mismatch - userAddress: [{}, {}, {}, {}], bill: [{}, {}, {}]",
          userAddress.getAddress(),
          userAddress.getLga(),
          userAddress.getLandmark(),
          userAddress.getState(),
          billData.getStreet(),
          billData.getCity(),
          billData.getState());
      throw new AddressVerificationException(MSG_ADDRESS_MISMATCH, ADDRESS_MISMATCH);
    }

    log.info("Utility bill address validation passed for user: {}", userAddress.getUserId());
  }

  public void validateBusinessDocumentAddress(
      JsonNode verificationResult, UserAddress userAddress) {
    BusinessDocumentVerificationData docData =
        objectMapper.convertValue(verificationResult, BusinessDocumentVerificationData.class);

    if (!"success".equalsIgnoreCase(docData.getStatus())) {
      throw new AddressVerificationException(
          MSG_ADDRESS_DOCUMENT_ANALYSIS_FAILED, ADDRESS_DOCUMENT_VERIFICATION_FAILED);
    }

    boolean streetMatches =
        containsMatch(userAddress.getAddress(), docData.getBusinessStreet())
            || containsMatch(userAddress.getLandmark(), docData.getBusinessStreet());

    boolean cityMatches =
        containsMatch(userAddress.getLga(), docData.getBusinessCity())
            || containsMatch(userAddress.getLandmark(), docData.getBusinessCity())
            || containsMatch(userAddress.getAddress(), docData.getBusinessCity());

    boolean lgaMatches =
        isBlank(docData.getBusinessLga())
            || containsMatch(userAddress.getLga(), docData.getBusinessLga());

    boolean stateMatches = containsMatch(userAddress.getState(), docData.getBusinessState());

    if (!streetMatches || !cityMatches || !lgaMatches || !stateMatches) {
      log.warn(
          "Business doc address mismatch - userAddress: [{}, {}, {}, {}], doc: [{}, {}, {}, {}]",
          userAddress.getAddress(),
          userAddress.getLga(),
          userAddress.getLandmark(),
          userAddress.getState(),
          docData.getBusinessStreet(),
          docData.getBusinessCity(),
          docData.getBusinessLga(),
          docData.getBusinessState());
      throw new AddressVerificationException(MSG_ADDRESS_MISMATCH, ADDRESS_MISMATCH);
    }

    log.info("Business document address validation passed for user: {}", userAddress.getUserId());
  }

  /**
   * Bidirectional fuzzy containment check with token-level matching. Returns true if there's
   * sufficient overlap between the two values.
   */
  private boolean containsMatch(String userValue, String documentValue) {
    if (isBlank(userValue) || isBlank(documentValue)) {
      return false;
    }

    String normalizedUser = normalizeAddress(userValue);
    String normalizedDoc = normalizeAddress(documentValue);

    // Direct containment check first
    if (normalizedUser.contains(normalizedDoc) || normalizedDoc.contains(normalizedUser)) {
      return true;
    }

    // Token-level fuzzy matching
    String[] userTokens = normalizedUser.split("\\s+");
    String[] docTokens = normalizedDoc.split("\\s+");

    int matchedTokens = 0;
    for (String docToken : docTokens) {
      if (docToken.length() < 2) continue; // skip tiny tokens
      for (String userToken : userTokens) {
        if (userToken.length() < 2) continue;
        if (isSimilar(userToken, docToken)) {
          matchedTokens++;
          break;
        }
      }
    }

    // At least half of the document tokens should match
    int significantDocTokens =
        (int) java.util.Arrays.stream(docTokens).filter(t -> t.length() >= 2).count();

    return significantDocTokens > 0 && matchedTokens >= Math.ceil(significantDocTokens / 2.0);
  }

  /**
   * Checks if two tokens are similar using: 1. Direct containment 2. Levenshtein distance relative
   * to token length
   */
  private boolean isSimilar(String a, String b) {
    if (a.contains(b) || b.contains(a)) {
      return true;
    }

    int distance = levenshteinDistance(a, b);
    int maxLength = Math.max(a.length(), b.length());

    // Allow ~30% character difference
    return distance <= Math.ceil(maxLength * 0.3);
  }

  private int levenshteinDistance(String a, String b) {
    int[][] dp = new int[a.length() + 1][b.length() + 1];

    for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
    for (int j = 0; j <= b.length(); j++) dp[0][j] = j;

    for (int i = 1; i <= a.length(); i++) {
      for (int j = 1; j <= b.length(); j++) {
        int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
        dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
      }
    }

    return dp[a.length()][b.length()];
  }

  private String normalizeAddress(String value) {
    return value
        .toLowerCase()
        .trim()
        .replaceAll("[,.]", "")
        .replaceAll("\\s+", " ")
        .replace("street", "st")
        .replace("avenue", "ave")
        .replace("road", "rd")
        .replace("close", "cl")
        .replace("crescent", "cres")
        .replace("drive", "dr")
        .replace("lane", "ln");
  }

  private boolean isBlank(String value) {
    return value == null || value.trim().isEmpty();
  }
}

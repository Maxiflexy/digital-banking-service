package com.fundquest.digitalbanking.usermanagement.util;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

import com.fundquest.digitalbanking.exception.IdentityVerificationException;
import com.fundquest.digitalbanking.identityverification.dto.response.InternalDocumentAnalyzeResponse.DocumentAnalyzeData;
import com.fundquest.digitalbanking.identityverification.dto.response.InternalDocumentAnalyzeResponse.TextDataField;
import com.fundquest.digitalbanking.models.entity.User;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@Slf4j
public class Tier3IdentityVerificationUtil {

  public void validateNameMatchesDocumentAnalysis(User user, DocumentAnalyzeData analyzeData) {
    List<TextDataField> textData = analyzeData.getTextData();
    if (textData == null || textData.isEmpty()) {
      log.warn("No text_data in document analysis for user: {}", user.getId());
      throw new IdentityVerificationException(
          MSG_TIER3_IDENTITY_NAME_MISMATCH, TIER3_IDENTITY_NAME_MISMATCH);
    }

    Map<String, String> fields =
        textData.stream()
            .filter(f -> StringUtils.hasText(f.getFieldKey()))
            .collect(
                Collectors.toMap(
                    TextDataField::getFieldKey,
                    f -> f.getValue() != null ? f.getValue() : "",
                    (a, b) -> a));

    String givenNames = fields.getOrDefault("given_names", "");
    String lastName = fields.getOrDefault("last_name", "");
    String firstName = fields.getOrDefault("first_name", "");

    // Combine all name tokens from the document into one normalised string
    String combinedDocName =
        (givenNames + " " + firstName + " " + lastName)
            .toLowerCase()
            .replaceAll("[,.]", " ")
            .replaceAll("\\s+", " ")
            .trim();

    if (combinedDocName.isEmpty()) {
      log.warn("No name data extractable from document analysis for user: {}", user.getId());
      throw new IdentityVerificationException(
          MSG_TIER3_IDENTITY_NAME_MISMATCH, TIER3_IDENTITY_NAME_MISMATCH);
    }

    boolean firstNameMatch =
        StringUtils.hasText(user.getFirstName())
            && documentNameContains(combinedDocName, user.getFirstName());

    // Only enforce lastName check when the document actually returned a last_name value
    boolean lastNameMatch =
        !StringUtils.hasText(lastName)
            || (StringUtils.hasText(user.getLastName())
                && documentNameContains(combinedDocName, user.getLastName()));

    if (!firstNameMatch && !lastNameMatch) {
      log.warn(
          "Tier 3 name mismatch for user: {} — combinedDocName: {}", user.getId(), combinedDocName);
      throw new IdentityVerificationException(
          MSG_TIER3_IDENTITY_NAME_MISMATCH, TIER3_IDENTITY_NAME_MISMATCH);
    }
  }

  /** Checks if any token of {@code nameToCheck} appears inside {@code combinedDocName}. */
  private boolean documentNameContains(String combinedDocName, String nameToCheck) {
    String normalised = nameToCheck.toLowerCase().trim();
    if (combinedDocName.contains(normalised)) return true;
    for (String token : normalised.split("\\s+")) {
      if (token.length() >= 2 && combinedDocName.contains(token)) return true;
    }
    return false;
  }
}

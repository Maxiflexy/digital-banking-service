package com.fundquest.digitalbanking.investment.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.INVESTMENT_TOKEN_INVALID;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.MSG_INVESTMENT_TOKEN_INVALID;

import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentProductType;
import com.fundquest.jwt.service.InvestmentKeyManager;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.binary.Hex;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InvestmentTokenService {

  private final InvestmentKeyManager investmentKeyManager;

  public String generate(
      String userId,
      BigDecimal amount,
      int tenorDays,
      String productConfigId,
      String settlementAccount,
      String planName,
      boolean autoRollover,
      InvestmentProductType productType,
      BigDecimal maturityAmount,
      BigDecimal grossInterestAmount,
      String maturityDate) {
    return generate(
        userId,
        amount,
        tenorDays,
        productConfigId,
        settlementAccount,
        planName,
        autoRollover,
        productType,
        maturityAmount,
        grossInterestAmount,
        maturityDate,
        null);
  }

  /**
   * @param extra additional fields to bind (GOAL_VEST schedule); omitted from the canonical string
   *     when blank so tokens for existing products are unchanged.
   */
  public String generate(
      String userId,
      BigDecimal amount,
      int tenorDays,
      String productConfigId,
      String settlementAccount,
      String planName,
      boolean autoRollover,
      InvestmentProductType productType,
      BigDecimal maturityAmount,
      BigDecimal grossInterestAmount,
      String maturityDate,
      String extra) {
    String canonical =
        userId
            + ":"
            + amount.stripTrailingZeros().toPlainString()
            + ":"
            + tenorDays
            + ":"
            + productConfigId
            + ":"
            + settlementAccount
            + ":"
            + (planName != null ? planName : "")
            + ":"
            + autoRollover
            + ":"
            + productType.name()
            + ":"
            + (maturityAmount != null ? maturityAmount.stripTrailingZeros().toPlainString() : "")
            + ":"
            + (grossInterestAmount != null
                ? grossInterestAmount.stripTrailingZeros().toPlainString()
                : "")
            + ":"
            + (maturityDate != null ? maturityDate : "")
            + (extra != null && !extra.isBlank() ? ":" + extra : "");
    return computeHmac(canonical);
  }

  public void verify(
      String token,
      String userId,
      BigDecimal amount,
      int tenorDays,
      String productConfigId,
      String settlementAccount,
      String planName,
      boolean autoRollover,
      InvestmentProductType productType,
      BigDecimal maturityAmount,
      BigDecimal grossInterestAmount,
      String maturityDate) {
    verify(
        token,
        userId,
        amount,
        tenorDays,
        productConfigId,
        settlementAccount,
        planName,
        autoRollover,
        productType,
        maturityAmount,
        grossInterestAmount,
        maturityDate,
        null);
  }

  public void verify(
      String token,
      String userId,
      BigDecimal amount,
      int tenorDays,
      String productConfigId,
      String settlementAccount,
      String planName,
      boolean autoRollover,
      InvestmentProductType productType,
      BigDecimal maturityAmount,
      BigDecimal grossInterestAmount,
      String maturityDate,
      String extra) {
    String expected =
        generate(
            userId,
            amount,
            tenorDays,
            productConfigId,
            settlementAccount,
            planName,
            autoRollover,
            productType,
            maturityAmount,
            grossInterestAmount,
            maturityDate,
            extra);
    if (!expected.equals(token)) {
      throw new BadRequestException(MSG_INVESTMENT_TOKEN_INVALID, INVESTMENT_TOKEN_INVALID);
    }
  }

  public String generateTopUp(String userId, String investmentId, BigDecimal topUpAmount) {
    String canonical =
        "topup:"
            + userId
            + ":"
            + investmentId
            + ":"
            + topUpAmount.stripTrailingZeros().toPlainString();
    return computeHmac(canonical);
  }

  public void verifyTopUp(
      String token, String userId, String investmentId, BigDecimal topUpAmount) {
    String expected = generateTopUp(userId, investmentId, topUpAmount);
    if (!expected.equals(token)) {
      throw new BadRequestException(MSG_INVESTMENT_TOKEN_INVALID, INVESTMENT_TOKEN_INVALID);
    }
  }

  public String generatePartialLiquidation(
      String userId, String investmentId, BigDecimal liquidationAmount) {
    String canonical =
        "partial-liquidate:"
            + userId
            + ":"
            + investmentId
            + ":"
            + liquidationAmount.stripTrailingZeros().toPlainString();
    return computeHmac(canonical);
  }

  public void verifyPartialLiquidation(
      String token, String userId, String investmentId, BigDecimal liquidationAmount) {
    String expected = generatePartialLiquidation(userId, investmentId, liquidationAmount);
    if (!expected.equals(token)) {
      throw new BadRequestException(MSG_INVESTMENT_TOKEN_INVALID, INVESTMENT_TOKEN_INVALID);
    }
  }

  public String generateFullLiquidation(String userId, String investmentId) {
    String canonical = "full-liquidate:" + userId + ":" + investmentId;
    return computeHmac(canonical);
  }

  public void verifyFullLiquidation(String token, String userId, String investmentId) {
    String expected = generateFullLiquidation(userId, investmentId);
    if (!expected.equals(token)) {
      throw new BadRequestException(MSG_INVESTMENT_TOKEN_INVALID, INVESTMENT_TOKEN_INVALID);
    }
  }

  private String computeHmac(String payload) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(
          new SecretKeySpec(
              investmentKeyManager.getPreviewSecret().getBytes(StandardCharsets.UTF_8),
              "HmacSHA256"));
      return Hex.encodeHexString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception e) {
      throw new RuntimeException("Failed to compute HMAC", e);
    }
  }
}

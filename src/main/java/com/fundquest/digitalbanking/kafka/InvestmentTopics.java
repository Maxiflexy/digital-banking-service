package com.fundquest.digitalbanking.kafka;

/**
 * Topics not yet in the shared fundquest-kafka-lib. Move to FundquestTopics once the lib is
 * released with them, then delete this class.
 */
public final class InvestmentTopics {

  /** Published when a user asks for a partial or full liquidation, for backoffice approval. */
  public static final String INVESTMENT_LIQUIDATION_REQUESTED =
      "fundquest.investment.liquidation.requested";

  private InvestmentTopics() {}
}

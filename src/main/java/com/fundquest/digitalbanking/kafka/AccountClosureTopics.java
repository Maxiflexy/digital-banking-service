package com.fundquest.digitalbanking.kafka;

/**
 * Topics not yet in the shared fundquest-kafka-lib. Move to FundquestTopics once the lib is
 * released with them, then delete this class.
 */
public final class AccountClosureTopics {

  /** Published by digital banking when a user asks to close their GoalVest account. */
  public static final String ACCOUNT_CLOSURE_REQUESTED = "fundquest.account.closure.requested";

  public static final String ACCOUNT_CLOSURE_COMPLETED = "fundquest.account.closure.completed";

  public static final String ACCOUNT_PROTECTION_UPDATE_REQUESTED =
      "fundquest.account.protection.update.requested";

  public static final String ACCOUNT_PROTECTION_UPDATE_COMPLETED =
      "fundquest.account.protection.update.completed";

  private AccountClosureTopics() {}
}

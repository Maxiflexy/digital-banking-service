package com.fundquest.digitalbanking.models.enumeration;

/** Why the customer is opening an account (the "Select Purpose of Account" onboarding screen). */
public enum AccountPurpose {
  GOAL_VEST,
  INVESTMENTS,
  LOAN,
  BILL_PAYMENT,
  OTHER;

  /** GOAL_VEST maps to a GOAL_VEST account; every other purpose uses the default QUEST_PAY. */
  public AccountType toAccountType() {
    return this == GOAL_VEST ? AccountType.GOAL_VEST : AccountType.QUEST_PAY;
  }
}

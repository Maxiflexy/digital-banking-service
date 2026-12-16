package com.fundquest.digitalbanking.investment.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** How a GOAL_VEST plan tops up its investment after the first payment. */
@Getter
@RequiredArgsConstructor
public enum ContributionFrequency {
  /** The first payment is the only contribution. */
  ONCE("Once"),
  /** A top-up every 30 days from the start date. */
  MONTHLY("Monthly");

  private final String label;
}

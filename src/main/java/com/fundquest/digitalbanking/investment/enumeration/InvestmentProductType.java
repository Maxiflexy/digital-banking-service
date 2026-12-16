package com.fundquest.digitalbanking.investment.enumeration;

public enum InvestmentProductType {
  QUEST_SAVE, // CBA: "QUEST STASH" (productCode 230)
  QUEST_LOCK, // CBA: "QUESTVAULT" (productCode 220)
  INSTANT_PAY, // CBA: "INSTANT VALUE NOTE" (productCode 210)
  GOAL_VEST, // CBA: "Goalvest Note" (mmDealId/pcCode 26, productTypeId 13)
  STABLE_FUND // CBA: "SECURED INCOME PLAN 500k < " or ""Platinum Note > 50M"
}

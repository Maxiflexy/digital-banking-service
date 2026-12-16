package com.fundquest.digitalbanking.vas.repository;

public interface FrequentVasProjection {
  String getCustomerId();

  String getBillerGroupSlug();

  String getBillerSlug();

  String getBillerName();

  long getCnt();
}

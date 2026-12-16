package com.fundquest.digitalbanking.investment.activity;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ActivityResponse {
  String investmentId;
  PagedList activities;

  @Value
  @Builder
  public static class PagedList {
    List<ActivityEntry> items;
    int page;
    int size;
    int totalPages;
    int totalRecords;
  }
}

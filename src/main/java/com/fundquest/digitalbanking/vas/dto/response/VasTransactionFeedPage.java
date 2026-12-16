package com.fundquest.digitalbanking.vas.dto.response;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VasTransactionFeedPage {

  private List<VasTransactionFeedItem> content;
  private int page;
  private int size;
  private long totalElements;
  private int totalPages;
}

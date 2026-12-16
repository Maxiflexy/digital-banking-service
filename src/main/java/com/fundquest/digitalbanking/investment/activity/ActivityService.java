package com.fundquest.digitalbanking.investment.activity;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.MSG_RESOURCE_NOT_FOUND;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.RESOURCE_NOT_FOUND;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.repository.FixedDepositInvestmentRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityService {

  private static final Comparator<ActivityEntry> NEWEST_FIRST =
      Comparator.comparing(ActivityEntry::getDate).reversed().thenComparing(ActivityEntry::getType);

  private final FixedDepositInvestmentRepository investmentRepository;
  private final List<ActivitySource> sources;

  @Transactional(readOnly = true)
  public ActivityResponse getActivities(String investmentId, int page, int size) {
    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(investmentId, getCurrentUserId())
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    List<ActivityEntry> all = new ArrayList<>();
    for (ActivitySource source : sources) {
      all.addAll(source.fetch(investment));
    }
    all.sort(NEWEST_FIRST);

    return ActivityResponse.builder()
        .investmentId(investmentId)
        .activities(page(all, page, size))
        .build();
  }

  private ActivityResponse.PagedList page(List<ActivityEntry> all, int page, int size) {
    int total = all.size();
    int totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
    int from = page * size;
    List<ActivityEntry> items =
        from < total ? all.subList(from, Math.min(from + size, total)) : List.of();
    return ActivityResponse.PagedList.builder()
        .items(items)
        .page(page)
        .size(size)
        .totalPages(totalPages)
        .totalRecords(total)
        .build();
  }
}

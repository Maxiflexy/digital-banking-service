package com.fundquest.digitalbanking.util;

import com.fundquest.digitalbanking.investment.enumeration.ContributionFrequency;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Pure date maths for GOAL_VEST contribution schedules. The first payment is taken when the plan is
 * created. A MONTHLY plan then tops up on day 30, 60, 90 ... after the start date, stopping at
 * {@code lastDate}. A ONCE plan has no further contributions.
 */
@Component
public class GoalvestScheduleCalculator {

  public static final int MONTHLY_INTERVAL_DAYS = 30;

  /**
   * First contribution after the first payment, or null if there is none within {@code lastDate}.
   */
  public LocalDate firstRunDate(
      ContributionFrequency frequency, LocalDate startDate, LocalDate lastDate) {
    if (frequency != ContributionFrequency.MONTHLY) {
      return null;
    }
    LocalDate candidate = startDate.plusDays(MONTHLY_INTERVAL_DAYS);
    return candidate.isAfter(lastDate) ? null : candidate;
  }

  /**
   * Next contribution strictly after {@code current}, or null if it falls after {@code lastDate}.
   */
  public LocalDate nextRunDate(
      ContributionFrequency frequency, LocalDate current, LocalDate lastDate) {
    if (frequency != ContributionFrequency.MONTHLY) {
      return null;
    }
    LocalDate candidate = current.plusDays(MONTHLY_INTERVAL_DAYS);
    return candidate.isAfter(lastDate) ? null : candidate;
  }

  public List<LocalDate> allRunDates(
      ContributionFrequency frequency, LocalDate startDate, LocalDate lastDate) {
    List<LocalDate> dates = new ArrayList<>();
    LocalDate d = firstRunDate(frequency, startDate, lastDate);
    while (d != null) {
      dates.add(d);
      d = nextRunDate(frequency, d, lastDate);
    }
    return dates;
  }
}

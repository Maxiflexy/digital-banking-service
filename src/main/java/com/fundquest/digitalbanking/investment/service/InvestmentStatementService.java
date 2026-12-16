package com.fundquest.digitalbanking.investment.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.gateway.CbaInvestmentGateway;
import com.fundquest.digitalbanking.gateway.dto.DailyAccrualsResponse;
import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.entity.InvestmentPartialWithdrawal;
import com.fundquest.digitalbanking.investment.entity.InvestmentTopUp;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import com.fundquest.digitalbanking.investment.repository.FixedDepositInvestmentRepository;
import com.fundquest.digitalbanking.investment.repository.InvestmentPartialWithdrawalRepository;
import com.fundquest.digitalbanking.investment.repository.InvestmentTopUpRepository;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.entity.UserAddress;
import com.fundquest.digitalbanking.notification.InvestmentStatementEmailPayload;
import com.fundquest.digitalbanking.notification.InvestmentStatementLinePayload;
import com.fundquest.digitalbanking.notification.NotificationServiceClient;
import com.fundquest.digitalbanking.repository.UserAddressRepository;
import com.fundquest.digitalbanking.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvestmentStatementService {

  private static final ZoneId LAGOS = ZoneId.of("Africa/Lagos");
  private static final int ACCRUAL_PAGE_SIZE = 100;
  private static final int MAX_ACCRUAL_PAGES = 30;

  private static final String CONTRIBUTION = "CONTRIBUTION";
  private static final String TOP_UP = "TOP_UP";
  private static final String EARNINGS = "EARNINGS";
  private static final String PARTIAL_WITHDRAWAL = "PARTIAL_WITHDRAWAL";
  private static final String FULL_LIQUIDATION = "FULL_LIQUIDATION";

  private static final List<String> SAME_DAY_ORDER =
      List.of(CONTRIBUTION, TOP_UP, EARNINGS, PARTIAL_WITHDRAWAL, FULL_LIQUIDATION);

  private final FixedDepositInvestmentRepository investmentRepository;
  private final InvestmentTopUpRepository topUpRepository;
  private final InvestmentPartialWithdrawalRepository partialWithdrawalRepository;
  private final CbaInvestmentGateway cbaInvestmentGateway;
  private final UserRepository userRepository;
  private final UserAddressRepository userAddressRepository;
  private final NotificationServiceClient notificationServiceClient;

  /** A dated line with the principal after it; the basis for opening/closing balances. */
  private record Line(LocalDate date, InvestmentStatementLinePayload payload) {}

  @Transactional(readOnly = true)
  public void sendStatementByEmail(String investmentId, String startDateStr, String endDateStr) {
    String userId = getCurrentUserId();

    LocalDate from = parseDate(startDateStr);
    LocalDate to = parseDate(endDateStr);
    if (to.isBefore(from) || to.isAfter(LocalDate.now(LAGOS))) {
      throw new BadRequestException("Invalid statement period", INVALID_REQUEST);
    }

    FixedDepositInvestment investment =
        investmentRepository
            .findByIdAndUserId(investmentId, userId)
            .orElseThrow(
                () -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND, RESOURCE_NOT_FOUND));

    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(MSG_USER_NOT_FOUND, USER_NOT_FOUND));

    List<Line> core = buildCoreLines(investment);
    List<Line> earnings = buildMonthlyEarnings(investment, core, from, to);

    List<Line> inPeriod = new ArrayList<>();
    for (Line line : core) {
      if (!line.date().isBefore(from) && !line.date().isAfter(to)) {
        inPeriod.add(line);
      }
    }
    inPeriod.addAll(earnings);
    inPeriod.sort(
        Comparator.comparing(Line::date)
            .thenComparing(l -> SAME_DAY_ORDER.indexOf(l.payload().getType())));

    BigDecimal interestAccrued = sum(inPeriod, EARNINGS, true);
    BigDecimal charges = BigDecimal.ZERO;
    for (Line l : inPeriod) {
      if (l.payload().getCharges() != null) {
        charges = charges.add(l.payload().getCharges());
      }
    }

    BigDecimal openingPrincipal = principalAt(core, from.minusDays(1));

    String addressLine1 = "";
    String addressLine2 = "";
    UserAddress address = userAddressRepository.findByUserId(userId).orElse(null);
    if (address != null) {
      addressLine1 = address.getAddress() != null ? address.getAddress() : "";
      addressLine2 =
          (address.getLga() != null ? address.getLga() : "")
              + ", "
              + (address.getState() != null ? address.getState() : "");
    }

    String holderName =
        ((user.getFirstName() != null ? user.getFirstName() : "")
                + " "
                + (user.getLastName() != null ? user.getLastName() : ""))
            .trim();

    notificationServiceClient.sendInvestmentStatement(
        InvestmentStatementEmailPayload.builder()
            .recipient(user.getEmail())
            .accountHolderName(holderName)
            .accountNumber(investment.getSettlementAccount())
            .statementReference(buildReference(investment))
            .planName(investment.getPlanName())
            .fromDate(from.toString())
            .toDate(to.toString())
            .addressLine1(addressLine1)
            .addressLine2(addressLine2)
            .currentPortfolioBalance(investment.getPrincipalAmount())
            .interestAccrued(interestAccrued)
            .charges(charges)
            .openingPrincipal(openingPrincipal != null ? openingPrincipal : BigDecimal.ZERO)
            .lines(inPeriod.stream().map(Line::payload).toList())
            .build());

    log.info(
        "Investment statement dispatched: investmentId={} period {} - {}", investmentId, from, to);
  }

  /** Contribution, top-ups, partial withdrawals and liquidation, oldest first, all time. */
  private List<Line> buildCoreLines(FixedDepositInvestment investment) {
    List<Line> lines = new ArrayList<>();

    if (investment.getInitialPrincipalAmount() != null && investment.getStartDate() != null) {
      lines.add(
          new Line(
              investment.getStartDate(),
              InvestmentStatementLinePayload.builder()
                  .date(investment.getStartDate().toString())
                  .type(CONTRIBUTION)
                  .amount(investment.getInitialPrincipalAmount())
                  .closingPrincipal(investment.getInitialPrincipalAmount())
                  .build()));
    }

    for (InvestmentTopUp t : topUpRepository.findByInvestmentId(investment.getId())) {
      BigDecimal opening =
          t.getPrincipalAfter() != null && t.getAmount() != null
              ? t.getPrincipalAfter().subtract(t.getAmount())
              : null;
      lines.add(
          new Line(
              t.getTopUpDate(),
              InvestmentStatementLinePayload.builder()
                  .date(t.getTopUpDate().toString())
                  .type(TOP_UP)
                  .openingPrincipal(opening)
                  .amount(t.getAmount())
                  .closingPrincipal(t.getPrincipalAfter())
                  .reference(t.getReference())
                  .build()));
    }

    for (InvestmentPartialWithdrawal w :
        partialWithdrawalRepository.findByInvestmentId(investment.getId())) {
      BigDecimal opening =
          w.getPrincipalAfter() != null && w.getAmount() != null
              ? w.getPrincipalAfter().add(w.getAmount())
              : null;
      lines.add(
          new Line(
              w.getWithdrawalDate(),
              InvestmentStatementLinePayload.builder()
                  .date(w.getWithdrawalDate().toString())
                  .type(PARTIAL_WITHDRAWAL)
                  .openingPrincipal(opening)
                  .principalRepaid(w.getAmount())
                  .charges(w.getFees())
                  .withholdingTax(w.getWithholdingTax())
                  .closingPrincipal(w.getPrincipalAfter())
                  .reference(w.getReference())
                  .build()));
    }

    lines.sort(
        Comparator.comparing(Line::date)
            .thenComparing(l -> SAME_DAY_ORDER.indexOf(l.payload().getType())));

    if (investment.getStatus() == InvestmentStatus.LIQUIDATED
        && investment.getLiquidationDate() != null) {
      BigDecimal before = principalAt(lines, investment.getLiquidationDate());
      lines.add(
          new Line(
              investment.getLiquidationDate(),
              InvestmentStatementLinePayload.builder()
                  .date(investment.getLiquidationDate().toString())
                  .type(FULL_LIQUIDATION)
                  .openingPrincipal(before)
                  .principalRepaid(before)
                  .charges(investment.getLiquidationPenalAmount())
                  .withholdingTax(investment.getLiquidationWhtAmount())
                  .amount(investment.getLiquidationPayout())
                  .closingPrincipal(BigDecimal.ZERO)
                  .build()));
    }
    return lines;
  }

  /** One earnings line per month in the period, totalled from CBA's daily accruals. */
  private List<Line> buildMonthlyEarnings(
      FixedDepositInvestment investment, List<Line> core, LocalDate from, LocalDate to) {
    if (investment.getDealId() == null) {
      return List.of();
    }

    Map<YearMonth, BigDecimal[]> byMonth = new TreeMap<>();
    try {
      int collected = 0;
      for (int page = 1; page <= MAX_ACCRUAL_PAGES; page++) {
        DailyAccrualsResponse response =
            cbaInvestmentGateway.getDailyAccruals(investment.getDealId(), page, ACCRUAL_PAGE_SIZE);
        if (response == null || response.getData() == null) {
          log.warn(
              "No accrual data from CBA for dealId={} page={}; statement sent without earnings",
              investment.getDealId(),
              page);
          return List.of();
        }
        if (response.getData().getEntries() == null || response.getData().getEntries().isEmpty()) {
          break;
        }
        DailyAccrualsResponse.Data data = response.getData();
        for (DailyAccrualsResponse.AccrualEntry e : data.getEntries()) {
          if (e.getDate() == null) {
            continue;
          }
          LocalDate day = LocalDate.parse(e.getDate().substring(0, 10));
          if (day.isBefore(from) || day.isAfter(to)) {
            continue;
          }
          BigDecimal[] totals =
              byMonth.computeIfAbsent(
                  YearMonth.from(day),
                  k -> new BigDecimal[] {BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});
          totals[0] = totals[0].add(nz(e.getDailyGrossInterest()));
          totals[1] = totals[1].add(nz(e.getWhtDeducted()));
          totals[2] = totals[2].add(nz(e.getDailyNetInterest()));
        }
        collected += data.getEntries().size();
        if (data.getTotalRecords() != null && collected >= data.getTotalRecords()) {
          break;
        }
      }
    } catch (Exception e) {
      log.warn(
          "CBA accruals fetch failed for dealId={}; statement sent without earnings: {}",
          investment.getDealId(),
          e.getMessage());
      return List.of();
    }

    List<Line> lines = new ArrayList<>();
    byMonth.forEach(
        (month, totals) -> {
          LocalDate date = month.atEndOfMonth().isAfter(to) ? to : month.atEndOfMonth();
          BigDecimal principal = principalAt(core, date);
          lines.add(
              new Line(
                  date,
                  InvestmentStatementLinePayload.builder()
                      .date(date.toString())
                      .type(EARNINGS)
                      .openingPrincipal(principal)
                      .interest(totals[0])
                      .withholdingTax(totals[1])
                      .netInterest(totals[2])
                      .closingPrincipal(principal)
                      .build()));
        });
    return lines;
  }

  /** Principal after the last line dated on or before the given day; null if none. */
  private BigDecimal principalAt(List<Line> core, LocalDate day) {
    BigDecimal principal = null;
    for (Line line : core) {
      if (!line.date().isAfter(day) && line.payload().getClosingPrincipal() != null) {
        principal = line.payload().getClosingPrincipal();
      }
    }
    return principal;
  }

  private BigDecimal sum(List<Line> lines, String type, boolean net) {
    BigDecimal total = BigDecimal.ZERO;
    for (Line l : lines) {
      if (type.equals(l.payload().getType())) {
        total = total.add(nz(net ? l.payload().getNetInterest() : l.payload().getAmount()));
      }
    }
    return total;
  }

  private BigDecimal nz(BigDecimal value) {
    return value != null ? value : BigDecimal.ZERO;
  }

  private LocalDate parseDate(String value) {
    try {
      return LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE);
    } catch (DateTimeParseException | NullPointerException e) {
      throw new BadRequestException("Dates must use the yyyy-MM-dd format", INVALID_REQUEST);
    }
  }

  private String buildReference(FixedDepositInvestment investment) {
    String id = investment.getId();
    String tail = id != null && id.length() > 6 ? id.substring(id.length() - 6) : id;
    return "FQ-INV-" + LocalDate.now(LAGOS).format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + tail;
  }
}

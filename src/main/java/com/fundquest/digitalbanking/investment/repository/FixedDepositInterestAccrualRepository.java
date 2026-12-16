package com.fundquest.digitalbanking.investment.repository;

import com.fundquest.digitalbanking.investment.entity.FixedDepositInterestAccrual;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FixedDepositInterestAccrualRepository
    extends JpaRepository<FixedDepositInterestAccrual, String> {

  List<FixedDepositInterestAccrual> findByInvestmentIdOrderByAccrualDateAsc(String investmentId);

  List<FixedDepositInterestAccrual> findByInvestmentIdAndAccrualDateBetweenOrderByAccrualDateAsc(
      String investmentId, LocalDate from, LocalDate to);

  Optional<FixedDepositInterestAccrual> findByInvestmentIdAndAccrualDate(
      String investmentId, LocalDate accrualDate);

  boolean existsByInvestmentIdAndAccrualDate(String investmentId, LocalDate accrualDate);

  Page<FixedDepositInterestAccrual> findByInvestmentIdOrderByAccrualDateDesc(
      String investmentId, Pageable pageable);

  @Query(
      """
      SELECT a FROM FixedDepositInterestAccrual a
      JOIN FETCH a.investment
      WHERE a.investment.id IN :investmentIds
      AND a.accrualDate BETWEEN :from AND :to
      ORDER BY a.accrualDate ASC
      """)
  List<FixedDepositInterestAccrual> findWithInvestmentByIdsAndDateBetween(
      @Param("investmentIds") List<String> investmentIds,
      @Param("from") LocalDate from,
      @Param("to") LocalDate to);
}

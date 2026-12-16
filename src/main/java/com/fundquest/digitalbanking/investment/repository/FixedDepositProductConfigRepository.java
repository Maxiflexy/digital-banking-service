package com.fundquest.digitalbanking.investment.repository;

import com.fundquest.digitalbanking.investment.entity.FixedDepositProductConfig;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FixedDepositProductConfigRepository
    extends JpaRepository<FixedDepositProductConfig, String> {

  @Query(
      """
      SELECT c FROM FixedDepositProductConfig c
      WHERE c.isActive = true
        AND c.productName NOT IN :excludedNames
        AND c.minTenorDays <= :tenorDays
        AND c.maxTenorDays >= :tenorDays
        AND c.minAmount <= :amount
        AND (c.maxAmount IS NULL OR c.maxAmount >= :amount)
      ORDER BY c.minTenorDays DESC, c.minAmount DESC
      """)
  List<FixedDepositProductConfig> findActiveConfigsForTenorAndAmount(
      @Param("tenorDays") int tenorDays,
      @Param("amount") BigDecimal amount,
      @Param("excludedNames") List<String> excludedNames);

  @Query(
      """
      SELECT c FROM FixedDepositProductConfig c
      WHERE c.isActive = true
        AND c.productName = :productName
        AND c.minTenorDays <= :tenorDays
        AND c.maxTenorDays >= :tenorDays
        AND c.minAmount <= :amount
      """)
  Optional<FixedDepositProductConfig> findActiveConfigByProductNameForTenorAndAmount(
      @Param("productName") String productName,
      @Param("tenorDays") int tenorDays,
      @Param("amount") BigDecimal amount);

  List<FixedDepositProductConfig> findByIsActiveTrueOrderByMinTenorDaysAscMinAmountAsc();

  Optional<FixedDepositProductConfig> findFirstByProductNameAndIsActiveTrue(String productName);

  Optional<FixedDepositProductConfig> findFirstByProductNameNotInAndIsActiveTrue(
      List<String> excludedNames);
}

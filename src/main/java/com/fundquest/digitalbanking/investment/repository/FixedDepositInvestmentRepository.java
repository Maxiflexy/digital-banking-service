package com.fundquest.digitalbanking.investment.repository;

import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentProductType;
import com.fundquest.digitalbanking.investment.enumeration.InvestmentStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FixedDepositInvestmentRepository
    extends JpaRepository<FixedDepositInvestment, String> {

  List<FixedDepositInvestment> findByUserIdOrderByCreatedAtDesc(String userId);

  List<FixedDepositInvestment> findByUserIdAndDealIdIn(String userId, Collection<String> dealIds);

  List<FixedDepositInvestment> findByUserIdAndProductTypeOrderByCreatedAtDesc(
      String userId, InvestmentProductType productType);

  boolean existsByUserIdAndProductType(String userId, InvestmentProductType productType);

  Optional<FixedDepositInvestment> findByIdAndUserId(String id, String userId);

  @Query("SELECT i FROM FixedDepositInvestment i JOIN FETCH i.productConfig WHERE i.id = :id")
  Optional<FixedDepositInvestment> findByIdWithProductConfig(@Param("id") String id);

  List<FixedDepositInvestment> findByStatus(InvestmentStatus status);

  List<FixedDepositInvestment> findByStatusIn(List<InvestmentStatus> statuses);

  @Query(
      "SELECT i FROM FixedDepositInvestment i "
          + "WHERE i.status = :status AND i.maturityDate <= :today")
  List<FixedDepositInvestment> findMaturedInvestments(
      @Param("status") InvestmentStatus status, @Param("today") LocalDate today);

  @Query(
      """
      SELECT DISTINCT i.productType
      FROM FixedDepositInvestment i
      WHERE i.userId = :userId
      """)
  List<InvestmentProductType> findDistinctProductTypesByUserId(@Param("userId") String userId);
}

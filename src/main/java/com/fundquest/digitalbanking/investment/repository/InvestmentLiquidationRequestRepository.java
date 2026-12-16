package com.fundquest.digitalbanking.investment.repository;

import com.fundquest.digitalbanking.investment.entity.InvestmentLiquidationRequest;
import com.fundquest.digitalbanking.investment.enumeration.LiquidationRequestStatus;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvestmentLiquidationRequestRepository
    extends JpaRepository<InvestmentLiquidationRequest, String> {

  Optional<InvestmentLiquidationRequest> findFirstByInvestmentIdAndStatus(
      String investmentId, LiquidationRequestStatus status);

  Optional<InvestmentLiquidationRequest> findFirstByInvestmentIdOrderByCreatedAtDesc(
      String investmentId);

  List<InvestmentLiquidationRequest> findByInvestmentIdInOrderByCreatedAtDesc(
      Collection<String> investmentIds);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select r from InvestmentLiquidationRequest r where r.id = :id")
  Optional<InvestmentLiquidationRequest> findByIdForUpdate(@Param("id") String id);
}

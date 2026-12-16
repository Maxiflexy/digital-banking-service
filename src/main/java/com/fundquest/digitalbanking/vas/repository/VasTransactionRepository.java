package com.fundquest.digitalbanking.vas.repository;

import com.fundquest.digitalbanking.vas.entity.VasTransaction;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VasTransactionRepository
    extends JpaRepository<VasTransaction, String>, JpaSpecificationExecutor<VasTransaction> {

  Optional<VasTransaction> findByPaymentReference(String paymentReference);

  Optional<VasTransaction> findByIdAndUserId(String id, String userId);

  Page<VasTransaction> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

  Page<VasTransaction> findByUserIdAndBillerGroupSlugOrderByCreatedAtDesc(
      String userId, String billerGroupSlug, Pageable pageable);

  @Query(
      value =
          """
          SELECT customer_id        AS customerId,
                 biller_group_slug  AS billerGroupSlug,
                 biller_slug        AS billerSlug,
                 biller_name        AS billerName,
                 COUNT(*)           AS cnt
          FROM vas_transactions
          WHERE user_id = :userId
            AND biller_group_slug = :billerGroupSlug
            AND status = 'CONFIRMED'
            AND deleted = false
          GROUP BY customer_id, biller_group_slug, biller_slug, biller_name
          ORDER BY cnt DESC
          LIMIT 3
          """,
      nativeQuery = true)
  List<FrequentVasProjection> findTop3Frequent(
      @Param("userId") String userId, @Param("billerGroupSlug") String billerGroupSlug);

  @Query(
      value =
          """
          SELECT CASE
                   WHEN biller_group_slug = 'AIRTIME_AND_DATA'
                        AND UPPER(package_slug) LIKE '%DATA_BUNDLE%' THEN 'DATA'
                   WHEN biller_group_slug = 'AIRTIME_AND_DATA' THEN 'AIRTIME'
                   WHEN biller_group_slug = 'ELECTRIC_DISCO' THEN 'ELECTRICITY'
                   WHEN biller_group_slug = 'PAY_TV' THEN 'CABLE_TV'
                   WHEN biller_group_slug = 'BETTING_AND_LOTTERY' THEN 'BETTING'
                   ELSE 'OTHER'
                 END                                                   AS billType,
                 status                                                AS status,
                 COUNT(*)                                              AS cnt,
                 COALESCE(SUM(amount), 0)                              AS totalValue,
                 COALESCE(SUM(convenience_fee), 0)                     AS providerCost
          FROM vas_transactions
          WHERE deleted = false
            AND bypass = false
            AND created_at >= :from
            AND created_at < :to
          GROUP BY billType, status
          """,
      nativeQuery = true)
  List<VasMetricsProjection> aggregateMetrics(
      @Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);

  @Query(
      value =
          """
          SELECT TO_CHAR(created_at AT TIME ZONE 'UTC', 'YYYY-MM')   AS month,
                 status                                                AS status,
                 COUNT(*)                                              AS cnt,
                 COALESCE(SUM(amount), 0)                              AS totalValue,
                 COALESCE(SUM(convenience_fee), 0)                     AS providerCost
          FROM vas_transactions
          WHERE deleted = false
            AND bypass = false
            AND created_at >= :from
            AND created_at < :to
          GROUP BY month, status
          """,
      nativeQuery = true)
  List<VasMonthlyMetricsProjection> aggregateMonthlyMetrics(
      @Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);
}

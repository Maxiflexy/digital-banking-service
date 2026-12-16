package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.UserBeneficiary;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserBeneficiaryRepository extends JpaRepository<UserBeneficiary, String> {

  boolean existsByUserIdAndAccountNumberAndBankName(
      String userId, String accountNumber, String bankName);

  Optional<UserBeneficiary> findByIdAndUserId(String id, String userId);

  java.util.List<UserBeneficiary> findByUserIdOrderByCreatedAtDesc(String userId);

  @Query(
      value =
          """
          SELECT * FROM user_beneficiaries
          WHERE deleted = false
          AND user_id = :userId
          AND (CAST(:search AS TEXT) IS NULL
            OR LOWER(account_name) LIKE LOWER(CONCAT('%', CAST(:search AS TEXT), '%'))
            OR LOWER(account_number) LIKE LOWER(CONCAT('%', CAST(:search AS TEXT), '%'))
            OR LOWER(bank_name) LIKE LOWER(CONCAT('%', CAST(:search AS TEXT), '%')))
          AND (CAST(:favourite AS BOOLEAN) IS NULL OR favourite = CAST(:favourite AS BOOLEAN))
          ORDER BY created_at DESC
          """,
      countQuery =
          """
          SELECT COUNT(*) FROM user_beneficiaries
          WHERE deleted = false
          AND user_id = :userId
          AND (CAST(:search AS TEXT) IS NULL
            OR LOWER(account_name) LIKE LOWER(CONCAT('%', CAST(:search AS TEXT), '%'))
            OR LOWER(account_number) LIKE LOWER(CONCAT('%', CAST(:search AS TEXT), '%'))
            OR LOWER(bank_name) LIKE LOWER(CONCAT('%', CAST(:search AS TEXT), '%')))
          AND (CAST(:favourite AS BOOLEAN) IS NULL OR favourite = CAST(:favourite AS BOOLEAN))
          """,
      nativeQuery = true)
  Page<UserBeneficiary> searchByUserId(
      @Param("userId") String userId,
      @Param("search") String search,
      @Param("favourite") Boolean favourite,
      Pageable pageable);
}

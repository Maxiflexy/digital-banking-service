package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.repository.projection.InvestmentUserProjection;
import com.fundquest.digitalbanking.repository.projection.UserProfileProjection;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

  boolean existsByPhoneNumber(String phoneNumber);

  boolean existsByBvn(String bvn);

  Optional<User> findByPhoneNumber(String phoneNumber);

  Optional<User> findByEmail(String email);

  Optional<User> findByCbaCustomerCode(String cbaCustomerCode);

  boolean existsByEmail(String email);

  boolean existsByEmailAndEmailVerifiedTrue(String email);

  boolean existsByEmailAndEmailVerifiedTrueAndIdNot(String email, String id);

  boolean existsByNin(String nin);

  Optional<User> findByNin(String nin);

  boolean existsByFirstNameAndLastNameAndDateOfBirth(
      String firstName, String lastName, LocalDate dateOfBirth);

  Optional<User> findByFirstNameAndLastNameAndDateOfBirth(
      String firstName, String lastName, LocalDate dateOfBirth);

  Optional<User> findByCbaCustomerId(Integer cbaCustomerId);

  @Query(
      "SELECT u.id as id, u.firstName as firstName, u.lastName as lastName,"
          + " u.cbaCustomerCode as cbaCustomerCode, u.cbaCustomerId as cbaCustomerId"
          + " FROM User u WHERE u.id = :id")
  Optional<InvestmentUserProjection> findInvestmentUserById(@Param("id") String id);

  @Query(
      "SELECT u.id as id, u.firstName as firstName, u.lastName as lastName,"
          + " u.middleName as middleName, u.email as email, u.phoneNumber as phoneNumber,"
          + " u.gender as gender, u.dateOfBirth as dateOfBirth, u.nin as nin,"
          + " u.ninVerified as ninVerified, u.bvn as bvn, u.bvnVerified as bvnVerified,"
          + " u.locationConsentGranted as locationConsentGranted,"
          + " u.smsAlert as smsAlert, u.emailAlert as emailAlert,"
          + " u.cbaCustomerId as cbaCustomerId"
          + " FROM User u WHERE u.id = :id")
  Optional<UserProfileProjection> findProfileById(@Param("id") String id);

  @Modifying
  @Query(
      "UPDATE User u SET u.email = null, u.emailVerified = false "
          + "WHERE u.email = :email AND (u.emailVerified IS NULL OR u.emailVerified = false) AND u.id != :excludeUserId")
  void clearUnverifiedEmailClaims(
      @Param("email") String email, @Param("excludeUserId") String excludeUserId);
}

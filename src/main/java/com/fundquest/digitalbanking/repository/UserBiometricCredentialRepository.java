package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.UserBiometricCredential;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserBiometricCredentialRepository
    extends JpaRepository<UserBiometricCredential, String> {

  Optional<UserBiometricCredential> findByTokenHashAndEnabledTrue(String tokenHash);

  List<UserBiometricCredential> findAllByUserIdAndEnabledTrue(String userId);

  @Modifying
  @Query(
      "UPDATE UserBiometricCredential c SET c.enabled = false WHERE c.userId = :userId AND c.enabled = true")
  void disableAllByUserId(@Param("userId") String userId);
}

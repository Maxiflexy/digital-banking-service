package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.UserTier3Identity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserTier3IdentityRepository extends JpaRepository<UserTier3Identity, String> {

  Optional<UserTier3Identity> findByUserId(String userId);
}

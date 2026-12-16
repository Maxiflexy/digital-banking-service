package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.UserNextOfKin;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserNextOfKinRepository extends JpaRepository<UserNextOfKin, String> {

  Optional<UserNextOfKin> findByUserId(String userId);
}

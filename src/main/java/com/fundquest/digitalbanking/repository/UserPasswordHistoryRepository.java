package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.UserPasswordHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserPasswordHistoryRepository extends JpaRepository<UserPasswordHistory, String> {

  List<UserPasswordHistory> findTop5ByUserIdOrderByCreatedAtDesc(String userId);

  @Modifying
  @Query(
      value =
          "DELETE FROM user_password_history WHERE user_id = :userId AND id NOT IN "
              + "(SELECT id FROM (SELECT id FROM user_password_history WHERE user_id = :userId"
              + " ORDER BY created_at DESC LIMIT :keepCount) AS sub)",
      nativeQuery = true)
  void deleteOldBeyondLimit(@Param("userId") String userId, @Param("keepCount") int keepCount);
}

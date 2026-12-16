package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.UserLocationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserLocationHistoryRepository extends JpaRepository<UserLocationHistory, String> {}

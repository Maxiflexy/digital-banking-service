package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.DeviceLoginHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeviceLoginHistoryRepository extends JpaRepository<DeviceLoginHistory, String> {

  List<DeviceLoginHistory> findTop10ByUserIdAndDeviceFingerprintOrderByLoginAtDesc(
      String userId, String deviceFingerprint);
}

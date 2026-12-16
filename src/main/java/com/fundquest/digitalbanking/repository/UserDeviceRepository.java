package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.UserDevice;
import com.fundquest.digitalbanking.models.enumeration.DeviceStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserDeviceRepository extends JpaRepository<UserDevice, String> {

  Optional<UserDevice> findByUserIdAndDeviceFingerprint(String userId, String deviceFingerprint);

  Optional<UserDevice> findByDeviceFingerprint(String deviceFingerprint);

  List<UserDevice> findByUserId(String userId);

  List<UserDevice> findByUserIdAndStatus(String userId, DeviceStatus status);

  boolean existsByUserIdAndDeviceFingerprintAndStatus(
      String userId, String deviceFingerprint, DeviceStatus status);

  @Query(
      "SELECT COUNT(d) FROM UserDevice d WHERE d.userId = :userId AND d.status = :status AND d.deleted = false")
  long countByUserIdAndStatus(@Param("userId") String userId, @Param("status") DeviceStatus status);

  @Modifying
  @Query(
      "UPDATE UserDevice d SET d.isPrimaryDevice = false WHERE d.userId = :userId AND d.deleted = false")
  void clearPrimaryDeviceForUser(@Param("userId") String userId);

  @Modifying
  @Query(
      "UPDATE UserDevice d SET d.status = :newStatus WHERE d.userId = :userId AND d.status = :currentStatus AND d.deleted = false")
  void updateStatusForAllDevices(
      @Param("userId") String userId,
      @Param("currentStatus") DeviceStatus currentStatus,
      @Param("newStatus") DeviceStatus newStatus);
}

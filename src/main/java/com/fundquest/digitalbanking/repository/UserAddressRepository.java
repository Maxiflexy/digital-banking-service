package com.fundquest.digitalbanking.repository;

import com.fundquest.digitalbanking.models.entity.UserAddress;
import com.fundquest.digitalbanking.repository.projection.AddressStatusProjection;
import com.fundquest.digitalbanking.repository.projection.UserAddressProjection;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserAddressRepository extends JpaRepository<UserAddress, String> {
  Optional<UserAddress> findByUserId(String userId);

  boolean existsByUserId(String userId);

  Optional<AddressStatusProjection> findAddressStatusByUserId(String userId);

  @Query(
      "SELECT ua.address as address, ua.addressStatus as addressStatus"
          + " FROM UserAddress ua WHERE ua.userId = :userId")
  Optional<UserAddressProjection> findAddressProfileByUserId(@Param("userId") String userId);
}

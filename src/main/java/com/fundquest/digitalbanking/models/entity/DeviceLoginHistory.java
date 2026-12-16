package com.fundquest.digitalbanking.models.entity;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Getter
@Setter
@Table(name = "device_login_history")
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE device_login_history SET deleted = true WHERE id=? AND version=?")
public class DeviceLoginHistory extends BaseEntity {

  @NotNull @Column(nullable = false, length = 26)
  private String userId;

  @NotNull @Column(nullable = false, length = 64)
  private String deviceFingerprint;

  @Column(length = 45)
  private String ipAddress;

  @NotNull @Column(nullable = false)
  private OffsetDateTime loginAt;
}

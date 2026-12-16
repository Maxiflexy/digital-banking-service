package com.fundquest.digitalbanking.models.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.models.enumeration.DeviceStatus;
import com.fundquest.digitalbanking.models.enumeration.converter.DeviceStatusConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@Table(name = "user_devices")
@EqualsAndHashCode(callSuper = false)
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE user_devices SET deleted = true WHERE id=? AND version=?")
public class UserDevice extends BaseEntity {

  @NotNull @Column(nullable = false, length = 26)
  private String userId;

  @NotNull @Column(nullable = false, unique = true, length = 64)
  private String deviceFingerprint;

  /** The raw device ID sent via X-Device-ID header. Null for legacy/browser entries. */
  @Column(length = 255)
  private String deviceId;

  @NotNull @Column(nullable = false, length = 100)
  private String deviceName;

  @NotNull @Column(nullable = false, length = 50)
  private String deviceType;

  @NotNull @Column(nullable = false, length = 255)
  private String osName;

  @Column(length = 50)
  private String osVersion;

  @Column(length = 100)
  private String browserName;

  @Column(length = 50)
  private String browserVersion;

  @Column(length = 512)
  private String userAgent;

  @Column(length = 45)
  private String lastUsedIpAddress;

  @NotNull @Convert(converter = DeviceStatusConverter.class)
  @Column(nullable = false, length = 25)
  private DeviceStatus status = DeviceStatus.PENDING_VERIFICATION;

  @Column(name = "verified_at")
  private OffsetDateTime verifiedAt;

  @Column(name = "last_used_at")
  private OffsetDateTime lastUsedAt;

  @NotNull @Column(name = "is_primary_device", nullable = false)
  private Boolean isPrimaryDevice = false;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "userId", referencedColumnName = "id", insertable = false, updatable = false)
  private User user;
}

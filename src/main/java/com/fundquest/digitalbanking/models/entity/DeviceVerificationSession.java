package com.fundquest.digitalbanking.models.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.models.enumeration.DeviceVerificationStatus;
import com.fundquest.digitalbanking.models.enumeration.converter.DeviceVerificationStatusConverter;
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
@Table(name = "device_verification_sessions")
@EqualsAndHashCode(callSuper = false)
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE device_verification_sessions SET deleted = true WHERE id=? AND version=?")
public class DeviceVerificationSession extends BaseEntity {

  @NotNull @Column(nullable = false, unique = true, length = 26)
  private String sessionReference;

  @NotNull @Column(nullable = false, length = 26)
  private String userId;

  @NotNull @Column(nullable = false, length = 64)
  private String deviceFingerprint;

  @NotNull @Column(nullable = false, length = 15)
  private String phoneNumber;

  @NotNull @Convert(converter = DeviceVerificationStatusConverter.class)
  @Column(nullable = false, length = 20)
  private DeviceVerificationStatus status = DeviceVerificationStatus.PENDING;

  @Column(name = "otp_sent", nullable = false)
  private Boolean otpSent = false;

  @Column(name = "otp_sent_at")
  private OffsetDateTime otpSentAt;

  @Column(name = "verified_at")
  private OffsetDateTime verifiedAt;

  @Column(name = "expires_at", nullable = false)
  private OffsetDateTime expiresAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "userId", referencedColumnName = "id", insertable = false, updatable = false)
  private User user;
}

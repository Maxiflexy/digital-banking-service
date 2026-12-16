package com.fundquest.digitalbanking.models.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fundquest.digitalbanking.common.entity.BaseEntity;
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
@Table(name = "user_biometric_credentials")
@EqualsAndHashCode(callSuper = false)
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE user_biometric_credentials SET deleted = true WHERE id=? AND version=?")
public class UserBiometricCredential extends BaseEntity {

  @NotNull @Column(nullable = false, length = 26)
  private String userId;

  @NotNull @Column(nullable = false, length = 64)
  private String deviceFingerprint;

  /** SHA-256 hash of the biometric token. The plaintext token is never stored. */
  @NotNull @Column(nullable = false, length = 64, unique = true)
  private String tokenHash;

  @NotNull @Column(nullable = false)
  private Boolean enabled = true;

  @NotNull @Column(nullable = false)
  private OffsetDateTime expiresAt;

  @Column private OffsetDateTime lastUsedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "userId", referencedColumnName = "id", insertable = false, updatable = false)
  private User user;
}

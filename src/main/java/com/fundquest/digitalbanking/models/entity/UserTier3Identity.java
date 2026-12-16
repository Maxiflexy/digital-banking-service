package com.fundquest.digitalbanking.models.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.models.enumeration.AddressStatus;
import com.fundquest.digitalbanking.models.enumeration.IdentityDocumentType;
import com.fundquest.digitalbanking.models.enumeration.converter.AddressStatusConverter;
import com.fundquest.digitalbanking.models.enumeration.converter.IdentityDocumentTypeConverter;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@Table(name = "user_tier3_identity")
@EqualsAndHashCode(callSuper = false)
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE user_tier3_identity SET deleted = true WHERE id=? AND version=?")
public class UserTier3Identity extends BaseEntity {

  @Column(name = "user_id", nullable = false, length = 26)
  private String userId;

  @Column(name = "is_politician")
  private Boolean isPolitician;

  @Convert(converter = IdentityDocumentTypeConverter.class)
  @Column(name = "identity_type", length = 50)
  private IdentityDocumentType identityType;

  @Column(name = "identity_number", length = 100)
  private String identityNumber;

  @Column(name = "date_of_issuance")
  private LocalDate dateOfIssuance;

  @Column(name = "date_of_expiry")
  private LocalDate dateOfExpiry;

  @Column(name = "document_file_name", length = 255)
  private String documentFileName;

  @Column(name = "document_file_url", length = 500)
  private String documentFileUrl;

  @Column(name = "document_cache_key", length = 255)
  private String documentCacheKey;

  @Column(name = "upgrade_pending")
  private Boolean upgradePending;

  @Convert(converter = AddressStatusConverter.class)
  @Column(name = "tier3_upgrade_status", length = 30)
  private AddressStatus tier3UpgradeStatus;
}

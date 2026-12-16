package com.fundquest.digitalbanking.models.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.models.enumeration.AddressDocumentType;
import com.fundquest.digitalbanking.models.enumeration.AddressStatus;
import com.fundquest.digitalbanking.models.enumeration.converter.AddressDocumentTypeConverter;
import com.fundquest.digitalbanking.models.enumeration.converter.AddressStatusConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@Table(name = "user_addresses")
@EqualsAndHashCode(callSuper = false)
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE user_addresses SET deleted = true WHERE id=? AND version=?")
public class UserAddress extends BaseEntity {

  @NotNull @Column(name = "user_id", nullable = false, length = 26)
  private String userId;

  @NotNull @Column(nullable = false, length = 100)
  private String state;

  @NotNull @Column(nullable = false, length = 100)
  private String lga;

  @NotNull @Column(nullable = false, length = 255)
  private String address;

  @Column(length = 255)
  private String landmark;

  @Column(name = "address_verified", nullable = false)
  private Boolean addressVerified = false;

  @NotNull @Convert(converter = AddressStatusConverter.class)
  @Column(name = "address_status", nullable = false, length = 30)
  private AddressStatus addressStatus = AddressStatus.SUBMITTED;

  @Convert(converter = AddressDocumentTypeConverter.class)
  @Column(name = "document_type", length = 30)
  private AddressDocumentType documentType;

  @Column(name = "file_name", length = 255)
  private String fileName;

  @Column(name = "file_url", length = 500)
  private String fileUrl;
}

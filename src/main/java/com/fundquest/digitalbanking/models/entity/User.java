package com.fundquest.digitalbanking.models.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.models.enumeration.Gender;
import com.fundquest.digitalbanking.models.enumeration.UserRole;
import com.fundquest.digitalbanking.models.enumeration.UserStatus;
import com.fundquest.digitalbanking.models.enumeration.converter.GenderConverter;
import com.fundquest.digitalbanking.models.enumeration.converter.UserRoleConverter;
import com.fundquest.digitalbanking.models.enumeration.converter.UserStatusConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@Table(name = "users")
@EqualsAndHashCode(callSuper = false)
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE users SET deleted = true WHERE id=? AND version=?")
public class User extends BaseEntity {

  @NotNull @Column(unique = true, nullable = false, length = 15)
  private String phoneNumber;

  @Column(unique = true, length = 11)
  private String bvn;

  @Column(length = 100)
  private String firstName;

  @Column(length = 100)
  private String lastName;

  @Column(length = 100)
  private String middleName;

  @Email
  @Column(unique = true)
  private String email;

  @Column private LocalDate dateOfBirth;

  @Convert(converter = GenderConverter.class)
  @Column(length = 20)
  private Gender gender;

  @Column private String password;

  @Column private String transactionPin;

  @Column private String passcode;

  @Column(length = 100)
  private String nationality;

  @Column(length = 100)
  private String stateOfOrigin;

  @Column(length = 100)
  private String lgaOfOrigin;

  @Column(length = 11)
  private String nin;

  @NotNull @Convert(converter = UserStatusConverter.class)
  @Column(nullable = false)
  private UserStatus status = UserStatus.ACTIVE;

  @Column(name = "email_verified", nullable = false)
  private Boolean emailVerified = false;

  @Column(name = "phone_verified", nullable = false)
  private Boolean phoneVerified = true;

  @NotNull @Convert(converter = UserRoleConverter.class)
  @Column(nullable = false)
  private UserRole role = UserRole.CUSTOMER;

  @Column(name = "bvn_verified", nullable = false)
  private Boolean bvnVerified = false;

  @Column(name = "nin_verified", nullable = false)
  private Boolean ninVerified = false;

  @Column(name = "onboarding_complete", nullable = false)
  private Boolean onboardingComplete = false;

  @Column(name = "cba_customer_id")
  private Integer cbaCustomerId;

  @Column(name = "cba_customer_code", length = 50)
  private String cbaCustomerCode;

  @Column(name = "backoffice_provisioned", nullable = false)
  private Boolean backofficeProvisioned = false;

  @Column(name = "location_consent_granted", nullable = false)
  private Boolean locationConsentGranted = false;

  @Column(name = "bvn_consent_granted", nullable = false)
  private Boolean bvnConsentGranted = false;

  @Column(name = "nin_consent_granted", nullable = false)
  private Boolean ninConsentGranted = false;

  @Column(name = "account_opening_consent_granted", nullable = false)
  private Boolean accountOpeningConsentGranted = false;

  @Column(name = "sms_alert", nullable = false)
  private Boolean smsAlert = true;

  @Column(name = "email_alert", nullable = false)
  private Boolean emailAlert = true;

  public boolean isAwaitingBackofficeOnboarding() {
    return Boolean.TRUE.equals(backofficeProvisioned) && !Boolean.TRUE.equals(onboardingComplete);
  }
}

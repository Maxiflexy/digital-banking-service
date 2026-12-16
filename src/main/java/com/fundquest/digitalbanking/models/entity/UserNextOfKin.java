package com.fundquest.digitalbanking.models.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.models.enumeration.Gender;
import com.fundquest.digitalbanking.models.enumeration.NextOfKinRelationship;
import com.fundquest.digitalbanking.models.enumeration.converter.GenderConverter;
import com.fundquest.digitalbanking.models.enumeration.converter.NextOfKinRelationshipConverter;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@Table(name = "user_next_of_kin")
@EqualsAndHashCode(callSuper = false)
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE user_next_of_kin SET deleted = true WHERE id=? AND version=?")
public class UserNextOfKin extends BaseEntity {

  @Column(name = "user_id", nullable = false, length = 26)
  private String userId;

  @Column(name = "full_name", nullable = false, length = 200)
  private String fullName;

  @Column(name = "phone_number", nullable = false, length = 20)
  private String phoneNumber;

  @Convert(converter = NextOfKinRelationshipConverter.class)
  @Column(name = "relationship", nullable = false, length = 50)
  private NextOfKinRelationship relationship;

  @Convert(converter = GenderConverter.class)
  @Column(name = "gender", nullable = false, length = 10)
  private Gender gender;

  @Column(name = "address", nullable = false, length = 500)
  private String address;

  @Column(name = "state", nullable = false, length = 100)
  private String state;

  // Null for customers provisioned by backoffice, which does not collect it
  @Column(name = "lga", length = 100)
  private String lga;

  @Column(name = "landmark", length = 255)
  private String landmark;

  @Column(name = "email", length = 255)
  private String email;

  @Column(name = "date_of_birth")
  private LocalDate dateOfBirth;
}

package com.fundquest.digitalbanking.models.entity;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "user_password_history",
    indexes = {
      @Index(name = "idx_pwd_history_user_id", columnList = "user_id"),
      @Index(name = "idx_pwd_history_user_created", columnList = "user_id, created_at DESC")
    })
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
public class UserPasswordHistory extends BaseEntity {

  @Column(name = "user_id", nullable = false, updatable = false)
  private String userId;

  @Column(name = "hashed_password", nullable = false, updatable = false)
  private String hashedPassword;
}

package com.fundquest.digitalbanking.models.entity;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "user_location_history")
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE user_location_history SET deleted = true WHERE id=? AND version=?")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
public class UserLocationHistory extends BaseEntity {

  @Column(name = "user_id", nullable = false, updatable = false)
  private String userId;

  @Column(nullable = false, precision = 10, scale = 8)
  private BigDecimal latitude;

  @Column(nullable = false, precision = 11, scale = 8)
  private BigDecimal longitude;

  @Column(name = "formatted_address", length = 500)
  private String formattedAddress;
}

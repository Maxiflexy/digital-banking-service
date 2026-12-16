package com.fundquest.digitalbanking.config.systemconfig.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fundquest.digitalbanking.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@Table(name = "system_configuration")
@EqualsAndHashCode(callSuper = false)
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE system_configuration SET deleted = true WHERE id=? AND version=?")
public class SystemConfig extends BaseEntity {

  @NotNull @Column(unique = true, nullable = false)
  private String configKey;

  @NotNull @Column(nullable = false, columnDefinition = "TEXT")
  private String configValue;

  private String description;

  @Column(columnDefinition = "TEXT")
  private String hidden;

  private Boolean canBeDeleted;

  private Boolean canBeUpdated;

  public Boolean getCanBeDeleted() {
    return Boolean.TRUE.equals(canBeDeleted);
  }

  public Boolean getCanBeUpdated() {
    return Boolean.TRUE.equals(canBeUpdated);
  }
}

package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.UserRole;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UserRoleConverter extends StringEnumConverter<UserRole> {
  public UserRoleConverter() {
    super(UserRole.class);
  }
}

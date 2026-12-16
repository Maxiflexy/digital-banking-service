package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.UserStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UserStatusConverter extends StringEnumConverter<UserStatus> {
  public UserStatusConverter() {
    super(UserStatus.class);
  }
}

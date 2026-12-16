package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.SessionType;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SessionTypeConverter extends StringEnumConverter<SessionType> {
  public SessionTypeConverter() {
    super(SessionType.class);
  }
}

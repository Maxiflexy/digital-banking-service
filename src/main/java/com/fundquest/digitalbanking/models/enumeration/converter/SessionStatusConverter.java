package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.SessionStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SessionStatusConverter extends StringEnumConverter<SessionStatus> {
  public SessionStatusConverter() {
    super(SessionStatus.class);
  }
}

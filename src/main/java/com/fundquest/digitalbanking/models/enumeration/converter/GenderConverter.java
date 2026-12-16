package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.Gender;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class GenderConverter extends StringEnumConverter<Gender> {
  public GenderConverter() {
    super(Gender.class);
  }
}

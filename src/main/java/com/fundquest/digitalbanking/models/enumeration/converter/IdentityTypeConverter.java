package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.IdentityType;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class IdentityTypeConverter extends StringEnumConverter<IdentityType> {
  public IdentityTypeConverter() {
    super(IdentityType.class);
  }
}

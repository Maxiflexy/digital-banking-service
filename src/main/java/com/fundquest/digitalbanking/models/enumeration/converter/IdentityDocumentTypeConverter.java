package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.IdentityDocumentType;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class IdentityDocumentTypeConverter extends StringEnumConverter<IdentityDocumentType> {

  public IdentityDocumentTypeConverter() {
    super(IdentityDocumentType.class);
  }
}

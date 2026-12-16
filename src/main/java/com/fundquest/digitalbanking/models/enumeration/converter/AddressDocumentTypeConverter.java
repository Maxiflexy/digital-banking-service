package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.AddressDocumentType;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AddressDocumentTypeConverter extends StringEnumConverter<AddressDocumentType> {
  public AddressDocumentTypeConverter() {
    super(AddressDocumentType.class);
  }
}

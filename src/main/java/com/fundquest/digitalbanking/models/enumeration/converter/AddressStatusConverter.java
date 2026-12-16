package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.AddressStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AddressStatusConverter extends StringEnumConverter<AddressStatus> {
  public AddressStatusConverter() {
    super(AddressStatus.class);
  }
}

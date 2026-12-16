package com.fundquest.digitalbanking.models.enumeration.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public abstract class StringEnumConverter<E extends Enum<E>>
    implements AttributeConverter<E, String> {

  private final Class<E> enumType;

  protected StringEnumConverter(Class<E> enumType) {
    this.enumType = enumType;
  }

  public String convertToDatabaseColumn(E attribute) {
    return attribute != null ? attribute.name() : null;
  }

  public E convertToEntityAttribute(String dbData) {
    return dbData != null ? Enum.valueOf(this.enumType, dbData) : null;
  }
}

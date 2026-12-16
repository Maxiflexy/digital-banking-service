package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.Currency;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CurrencyConverter extends StringEnumConverter<Currency> {
  public CurrencyConverter() {
    super(Currency.class);
  }
}

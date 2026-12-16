package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.AccountPurpose;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AccountPurposeConverter extends StringEnumConverter<AccountPurpose> {
  public AccountPurposeConverter() {
    super(AccountPurpose.class);
  }
}

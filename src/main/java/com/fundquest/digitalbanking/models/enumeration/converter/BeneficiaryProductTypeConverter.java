package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.BeneficiaryProductType;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class BeneficiaryProductTypeConverter extends StringEnumConverter<BeneficiaryProductType> {
  public BeneficiaryProductTypeConverter() {
    super(BeneficiaryProductType.class);
  }
}

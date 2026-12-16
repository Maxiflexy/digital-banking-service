package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.RegistrationStep;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RegistrationStepConverter extends StringEnumConverter<RegistrationStep> {
  public RegistrationStepConverter() {
    super(RegistrationStep.class);
  }
}

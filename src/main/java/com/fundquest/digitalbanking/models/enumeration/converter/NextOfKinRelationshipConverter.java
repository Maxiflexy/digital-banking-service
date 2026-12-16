package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.NextOfKinRelationship;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class NextOfKinRelationshipConverter extends StringEnumConverter<NextOfKinRelationship> {
  public NextOfKinRelationshipConverter() {
    super(NextOfKinRelationship.class);
  }
}

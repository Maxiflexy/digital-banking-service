package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.DeviceVerificationStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class DeviceVerificationStatusConverter
    extends StringEnumConverter<DeviceVerificationStatus> {
  public DeviceVerificationStatusConverter() {
    super(DeviceVerificationStatus.class);
  }
}

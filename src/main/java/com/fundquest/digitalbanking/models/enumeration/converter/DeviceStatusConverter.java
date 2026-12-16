package com.fundquest.digitalbanking.models.enumeration.converter;

import com.fundquest.digitalbanking.models.enumeration.DeviceStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class DeviceStatusConverter extends StringEnumConverter<DeviceStatus> {
  public DeviceStatusConverter() {
    super(DeviceStatus.class);
  }
}

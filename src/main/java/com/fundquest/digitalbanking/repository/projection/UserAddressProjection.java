package com.fundquest.digitalbanking.repository.projection;

import com.fundquest.digitalbanking.models.enumeration.AddressStatus;

public interface UserAddressProjection {
  String getAddress();

  AddressStatus getAddressStatus();
}

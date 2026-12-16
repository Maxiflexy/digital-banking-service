package com.fundquest.digitalbanking.repository.projection;

import com.fundquest.digitalbanking.models.enumeration.Gender;
import java.time.LocalDate;

public interface UserProfileProjection {
  String getId();

  String getFirstName();

  String getLastName();

  String getMiddleName();

  String getEmail();

  String getPhoneNumber();

  Gender getGender();

  LocalDate getDateOfBirth();

  String getNin();

  Boolean getNinVerified();

  String getBvn();

  Boolean getBvnVerified();

  Boolean getLocationConsentGranted();

  Boolean getSmsAlert();

  Boolean getEmailAlert();

  Integer getCbaCustomerId();
}

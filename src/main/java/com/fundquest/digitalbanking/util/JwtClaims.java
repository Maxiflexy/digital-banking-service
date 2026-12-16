package com.fundquest.digitalbanking.util;

import com.fundquest.digitalbanking.models.entity.User;
import java.util.HashMap;
import java.util.Map;
import lombok.experimental.UtilityClass;

@UtilityClass
public class JwtClaims {

  public static final String CUSTOMER_CODE = "customerCode";

  public static Map<String, Object> forUser(User user) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("phoneNumber", user.getPhoneNumber());

    if (user.getCbaCustomerCode() != null) {
      claims.put(CUSTOMER_CODE, String.valueOf(user.getCbaCustomerCode()));
    }

    return claims;
  }
}

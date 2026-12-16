package com.fundquest.digitalbanking.util;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

import com.fundquest.digitalbanking.exception.AuthenticationException;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Slf4j
@UtilityClass
public class SecurityUtil {

  public static String getCurrentUserId() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (authentication == null || authentication.getPrincipal() == null) {
      log.error("No authentication found in security context");
      throw new AuthenticationException(MSG_UNAUTHORIZED, UNAUTHORIZED);
    }

    if (!(authentication.getPrincipal() instanceof String)) {
      log.error(
          "Invalid principal type in security context: {}",
          authentication.getPrincipal().getClass().getName());
      throw new AuthenticationException(MSG_UNAUTHORIZED, UNAUTHORIZED);
    }

    return (String) authentication.getPrincipal();
  }

  public static String getCurrentUserRole() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (authentication == null || authentication.getAuthorities() == null) {
      log.warn("No authentication or authorities found in security context");
      return null;
    }

    return authentication.getAuthorities().stream()
        .findFirst()
        .map(grantedAuthority -> grantedAuthority.getAuthority().replace("ROLE_", ""))
        .orElse(null);
  }

  public static boolean hasRole(String role) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (authentication == null || authentication.getAuthorities() == null) {
      return false;
    }

    return authentication.getAuthorities().stream()
        .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
  }

  public static boolean isAuthenticated() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    return authentication != null
        && authentication.isAuthenticated()
        && !(authentication.getPrincipal() instanceof String
            && authentication.getPrincipal().equals("anonymousUser"));
  }

  public static Authentication getAuthentication() {
    return SecurityContextHolder.getContext().getAuthentication();
  }

  public static void clearSecurityContext() {
    SecurityContextHolder.clearContext();
    log.debug("Security context cleared");
  }
}

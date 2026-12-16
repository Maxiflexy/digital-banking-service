package com.fundquest.digitalbanking.common.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SystemConfigKeyConstant {

  // Encryption Keys
  public static final String FUNDQUEST_ENCRYPTION_PUBLIC_KEY = "fundquest.encryption.public-key";
  public static final String FUNDQUEST_ENCRYPTION_PRIVATE_KEY = "fundquest.encryption.private-key";
  public static final String FUNDQUEST_ENCRYPTION_DELIMITER = "fundquest.encryption.delimiter";
  public static final String FUNDQUEST_ENCRYPTION_EXCLUDED_PATHS =
      "fundquest.encryption.excluded-paths";

  // Token Keys
  public static final String FUNDQUEST_TOKEN_PUBLIC_KEY = "fundquest.token.public-key";
  public static final String FUNDQUEST_TOKEN_SECRET_KEY = "fundquest.token.secret-key";

  // OAuth
  public static final String OAUTH_RESOURCE_SERVER_RESOURCE_ID =
      "oauth.resource-server.resource-id";
  public static final String OAUTH_RESOURCE_SERVER_RESOURCE_IDS =
      "oauth.resource-server.resource-ids";
}

package com.fundquest.digitalbanking.common.constant;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AppConstants {

  // ============= SPRING-MANAGED INSTANCE =============
  @Getter
  @Value("${fundquest.service.code:}")
  private String serviceCode;

  @Getter
  @Value("${fundquest.service.name:}")
  private String serviceName;

  @Getter private static AppConstants instance;

  @PostConstruct
  public void init() {
    instance = this;
  }

  // ============= TRACING =============
  public static final String APP_TRACE_ID = "appTraceId";

  // ============= API BASE PATHS =============
  public static final String API_VERSION_V1 = "/api/v1";
  public static final String AUTH_BASE_PATH = API_VERSION_V1 + "/auth";
  public static final String ONBOARDING_BASE_PATH = API_VERSION_V1 + "/onboarding";
  public static final String USER_MANAGEMENT_BASE_PATH = API_VERSION_V1 + "/users";
  public static final String BENEFICIARY_BASE_PATH = USER_MANAGEMENT_BASE_PATH + "/beneficiaries";
  public static final String INVESTMENT_BASE_PATH = API_VERSION_V1 + "/investments";
  public static final String FIXED_DEPOSIT_BASE_PATH = INVESTMENT_BASE_PATH + "/fixed-deposit";
  public static final String PRODUCT_NAME_QUEST_VAULT = "QuestVault";
  public static final String PRODUCT_NAME_INSTANT_VALUE_NOTE = "InstantValueNote";
  public static final String PRODUCT_NAME_SECURED_INCOME = "Secured Income Plan";
  public static final String PRODUCT_NAME_STABLE_INCOME = "Platinum Note";
  public static final String PRODUCT_NAME_GOAL_VEST = "Goalvest Note";
  public static final String BENEFICIARY_ID_ENDPOINT = "/{id}";
  public static final String BENEFICIARY_FAVOURITE_ENDPOINT = "/{id}/favourite";

  // ============= API ENDPOINTS =============
  // Auth
  public static final String LOGIN_ENDPOINT = "/login";
  public static final String LOGOUT_ENDPOINT = "/logout";
  public static final String REFRESH_TOKEN_ENDPOINT = "/refresh";
  public static final String DASHBOARD_ACCESS_ENDPOINT = "/dashboard-access";
  public static final String INITIATE_PASSWORD_RECOVERY_ENDPOINT = "/password-recovery/initiate";
  public static final String RESEND_PASSWORD_RECOVERY_OTP_ENDPOINT =
      "/password-recovery/resend-otp";
  public static final String VERIFY_PASSWORD_RECOVERY_OTP_ENDPOINT =
      "/password-recovery/verify-otp";
  public static final String RESET_PASSWORD_ENDPOINT = "/password-recovery/reset";
  public static final String BIOMETRIC_SETUP_ENDPOINT = "/biometric/setup";
  public static final String BIOMETRIC_LOGIN_ENDPOINT = "/biometric/login";
  public static final String BIOMETRIC_REVOKE_ENDPOINT = "/biometric/revoke";
  public static final String PASSCODE_SETUP_ENDPOINT = "/passcode/setup";
  public static final String VALIDATE_PIN_ENDPOINT = "/validate-pin";

  // Onboarding / Registration
  public static final String PHONE_NUMBER_ENDPOINT = "/phone-number";
  public static final String VERIFY_OTP_ENDPOINT = "/verify-otp";
  public static final String RESEND_OTP_ENDPOINT = "/resend-otp";
  public static final String VERIFY_BVN_ENDPOINT = "/verify-bvn";
  public static final String CONFIRM_IDENTITY_ENDPOINT = "/confirm-identity";
  public static final String ACCOUNT_PURPOSE_ENDPOINT = "/account-purpose";
  public static final String PASSWORD_SETUP_ENDPOINT = "/password-setup";
  public static final String IDENTITY_TYPE_SELECTION_ENDPOINT = "/identity-type-selection";
  public static final String IDENTITY_VERIFICATION_ENDPOINT = "/identity-verification";
  public static final String SELFIE_VERIFICATION_ENDPOINT = "/selfie-verification";
  public static final String TRANSACTION_PIN_SETUP_ENDPOINT = "/transaction-pin-setup";
  public static final String ACCOUNT_CREATION_ENDPOINT = "/account-creation";
  public static final String COMPLETE_REGISTRATION_ENDPOINT = "/complete";
  public static final String RESUME_ONBOARDING_ENDPOINT = "/resume";
  public static final String EMAIL_CAPTURE_ENDPOINT = "/email";
  public static final String VERIFY_EMAIL_OTP_ENDPOINT = "/verify-email-otp";
  public static final String RESEND_EMAIL_OTP_ENDPOINT = "/resend-email-otp";
  public static final String EXISTING_CUSTOMER_ENDPOINT = "/existing-customer";

  // Backoffice-provisioned customer onboarding
  public static final String CUSTOMER_ACTIVATION_BASE_PATH = ONBOARDING_BASE_PATH + "/activation";
  public static final String CUSTOMER_ACTIVATION_PIN_ENDPOINT = "/transaction-pin";
  public static final String CUSTOMER_ACTIVATION_PURPOSE_ENDPOINT = "/account-purpose";
  public static final String BACKOFFICE_ONBOARDING_SESSION_PREFIX =
      "backoffice_onboarding:session:";
  public static final int MAX_BACKOFFICE_ONBOARDING_OTP_ATTEMPTS = 5;
  public static final long BACKOFFICE_ONBOARDING_SESSION_TTL_SECONDS = 15 * 60L;
  public static final String STEP_OTP_VERIFICATION = "OTP_VERIFICATION";
  public static final String STEP_PASSWORD_SETUP = "PASSWORD_SETUP";
  public static final String STEP_TRANSACTION_PIN_SETUP = "TRANSACTION_PIN_SETUP";
  public static final String STEP_ACCOUNT_PURPOSE = "ACCOUNT_PURPOSE";
  public static final String STEP_DASHBOARD = "DASHBOARD";
  public static final String MSG_OTP_SENT_BACKOFFICE = "OTP sent successfully";
  public static final String MSG_TRANSACTION_PIN_SAVED = "Transaction PIN saved";
  public static final String MSG_ACCOUNT_PURPOSE_REQUIRED =
      "Please specify the purpose of your account";
  public static final String EXISTING_CUSTOMER_VERIFY_OTP_ENDPOINT =
      "/existing-customer/verify-otp";
  public static final String EXISTING_CUSTOMER_PASSWORD_SETUP_ENDPOINT =
      "/existing-customer/password-setup";
  public static final String EXISTING_CUSTOMER_TRANSACTION_PIN_SETUP_ENDPOINT =
      "/existing-customer/transaction-pin-setup";
  public static final String EXISTING_CUSTOMER_RESEND_OTP_ENDPOINT =
      "/existing-customer/resend-otp";

  // Device Verification
  public static final String INITIATE_DEVICE_VERIFICATION_ENDPOINT =
      "/initiate-device-verification";
  public static final String VERIFY_DEVICE_ENDPOINT = "/verify-device";

  // User Management
  public static final String PROFILE_ENDPOINT = "/profile";
  public static final String NOTIFICATION_PREFERENCES_ENDPOINT = "/notification-preferences";
  public static final String DEVICES_ENDPOINT = "/devices";
  public static final String DEVICE_ID_ENDPOINT = "/devices/{deviceId}";
  public static final String DEVICES_OTHERS_ENDPOINT = "/devices/others";
  public static final String MANAGE_DEVICES_ENDPOINT = "/devices/manage";
  public static final String CHANGE_PASSWORD_INITIATE_ENDPOINT = "/change-password/initiate";
  public static final String CHANGE_PASSWORD_VERIFY_OTP_ENDPOINT = "/change-password/verify-otp";
  public static final String CHANGE_PASSWORD_RESEND_OTP_ENDPOINT = "/change-password/resend-otp";
  public static final String CHANGE_PASSWORD_CONFIRM_ENDPOINT = "/change-password/confirm";
  public static final String CHANGE_PIN_VERIFY_OLD_ENDPOINT = "/change-pin/verify-old";
  public static final String CHANGE_PIN_CONFIRM_ENDPOINT = "/change-pin/confirm";
  public static final String CHANGE_PHONE_INITIATE_ENDPOINT = "/change-phone/initiate";
  public static final String CHANGE_PHONE_VERIFY_OTP_ENDPOINT = "/change-phone/verify-otp";
  public static final String CHANGE_PHONE_RESEND_OTP_ENDPOINT = "/change-phone/resend-otp";
  public static final String CHANGE_PHONE_CONFIRM_ENDPOINT = "/change-phone/confirm";
  public static final String CHANGE_ADDRESS_ENDPOINT = "/change-address";
  public static final String CHANGE_ADDRESS_DOCUMENT_ENDPOINT = "/change-address/document";
  public static final String CHANGE_ADDRESS_PENDING_PREFIX = "change_address:pending:";
  public static final long CHANGE_ADDRESS_PENDING_TTL_SECONDS = 1800L; // 30 minutes
  public static final String CHANGE_EMAIL_INITIATE_ENDPOINT = "/change-email/initiate";
  public static final String CHANGE_EMAIL_VERIFY_OTP_ENDPOINT = "/change-email/verify-otp";
  public static final String CHANGE_EMAIL_RESEND_OTP_ENDPOINT = "/change-email/resend-otp";
  public static final String CHANGE_EMAIL_CONFIRM_ENDPOINT = "/change-email/confirm";
  public static final String FORGOT_PIN_INITIATE_ENDPOINT = "/forgot-pin/initiate";
  public static final String FORGOT_PIN_VERIFY_OTP_ENDPOINT = "/forgot-pin/verify-otp";
  public static final String FORGOT_PIN_RESEND_OTP_ENDPOINT = "/forgot-pin/resend-otp";
  public static final String FORGOT_PIN_CONFIRM_ENDPOINT = "/forgot-pin/confirm";
  public static final String LOCATION_CONSENT_ENDPOINT = "/location-consent";
  public static final String LOCATION_CAPTURE_ENDPOINT = "/location";
  public static final String TIER_UPGRADE_STATUS_ENDPOINT = "/tier-upgrade-status";
  public static final String TIER_UPGRADE_VERIFY_IDENTITY_ENDPOINT =
      "/tier-upgrade/verify-identity";
  public static final String TIER_UPGRADE_STATES_ENDPOINT = "/tier-upgrade/states";
  public static final String TIER_UPGRADE_LGAS_ENDPOINT = "/tier-upgrade/lgas";
  public static final String TIER_UPGRADE_REVERSE_GEOCODE_ENDPOINT =
      "/tier-upgrade/reverse-geocode";
  public static final String TIER_UPGRADE_SUBMIT_ADDRESS_ENDPOINT = "/tier-upgrade/address";
  public static final String TIER_UPGRADE_UPLOAD_DOCUMENT_ENDPOINT =
      "/tier-upgrade/address/document/upload";
  public static final String TIER_UPGRADE_SUBMIT_DOCUMENT_ENDPOINT =
      "/tier-upgrade/address/document/submit";
  public static final String TIER_UPGRADE_DOCUMENT_TYPES_ENDPOINT =
      "/tier-upgrade/address/document-types";
  public static final String TIER_UPGRADE_ADDRESS_SUGGEST_ENDPOINT =
      "/tier-upgrade/address/suggest";
  public static final String TIER_UPGRADE_IDENTITY_CONSENT_ENDPOINT =
      "/tier-upgrade/identity-consent";

  // Auth - Test
  public static final String UNLOCK_ACCOUNT_TEST_ENDPOINT = "/test/unlock/{userId}";

  // Tier 3 Identity
  public static final String TIER3_IDENTITY_DOCUMENT_TYPES_ENDPOINT =
      "/tier-upgrade/tier3/identity/document-types";
  public static final String TIER3_IDENTITY_UPLOAD_DOCUMENT_ENDPOINT =
      "/tier-upgrade/tier3/identity/document/upload";
  public static final String TIER3_IDENTITY_SUBMIT_ENDPOINT = "/tier-upgrade/tier3/identity/submit";

  // Tier 3 Next of Kin
  public static final String TIER3_NEXT_OF_KIN_SUBMIT_ENDPOINT =
      "/tier-upgrade/tier3/next-of-kin/submit";

  // Identity Consent
  public static final String IDENTITY_CONSENT_ENDPOINT = "/identity-consent";
  public static final String IDENTITY_TYPE_BVN = "BVN";
  public static final String IDENTITY_TYPE_NIN = "NIN";

  // Account Opening Consent
  public static final String ACCOUNT_OPENING_CONSENT_ENDPOINT = "/account-opening-consent";

  // ============= HTTP HEADERS =============
  public static final String AUTHORIZATION_HEADER = "Authorization";
  public static final String BEARER_PREFIX = "Bearer ";
  public static final String TOKEN_TYPE_BEARER = "Bearer";

  // ============= DEFAULTS =============
  public static final String DEFAULT_BANK_NAME = "FundQuest";

  // ============= CLIENT TYPES =============
  public static final String CLIENT_TYPE_MOBILE = "MOBILE";
  public static final String CLIENT_TYPE_BROWSER = "BROWSER";
  public static final String CONTENT_TYPE_JSON = "application/json";

  // ============= IDENTITY VERIFICATION SERVICE PATHS =============
  public static final String IV_API_KEY_HEADER = "x-api-key";
  public static final String IV_VERIFICATION_STATUS_SUCCESS = "SUCCESS";
  public static final String IV_BVN_LOOKUP_PATH = "/api/v1/identity-verification/bvn/lookup";
  public static final String IV_NIN_LOOKUP_PATH = "/api/v1/identity-verification/nin/lookup";
  public static final String IV_BVN_SELFIE_PATH = "/api/v1/identity-verification/bvn/verify-selfie";
  public static final String IV_NIN_SELFIE_PATH = "/api/v1/identity-verification/nin/verify-selfie";
  public static final String IV_STATES_PATH = "/api/v1/address-verification/states";
  public static final String IV_LGAS_PATH = "/api/v1/address-verification/lgas";
  public static final String IV_REVERSE_GEOCODE_PATH =
      "/api/v1/address-verification/reverse-geocode";
  public static final String IV_ADDRESS_SUGGEST_PATH = "/api/v1/address-verification/suggest";
  public static final String IV_DOCUMENT_UPLOAD_PATH = "/api/v1/documents/upload";
  public static final String IV_UTILITY_BILL_VERIFY_PATH =
      "/api/v1/document-verification/utility-bill";
  public static final String IV_BUSINESS_DOCUMENT_VERIFY_PATH =
      "/api/v1/document-verification/business-document";
  public static final String IV_DOCUMENT_ANALYZE_PATH = "/api/v1/document-verification/analyze";

  // ============= CACHE KEYS & PREFIXES =============
  public static final String CHANGE_PWD_OTP_PREFIX = "change-pwd:otp:";
  public static final String CHANGE_PWD_SESSION_PREFIX = "change-pwd:session:";
  public static final String CHANGE_PWD_VERIFIED_PREFIX = "change-pwd:verified:";
  public static final String CHANGE_PWD_RESEND_COOLDOWN_PREFIX = "change-pwd:resend-cooldown:";
  public static final String CHANGE_PWD_RESEND_COUNT_PREFIX = "change-pwd:resend-count:";
  public static final String CHANGE_PIN_SESSION_PREFIX = "change-pin:session:";
  public static final String CHANGE_PHONE_OTP_PREFIX = "change-phone:otp:";
  public static final String CHANGE_PHONE_SESSION_PREFIX = "change-phone:session:";
  public static final String CHANGE_PHONE_VERIFIED_PREFIX = "change-phone:verified:";
  public static final String CHANGE_PHONE_RESEND_COOLDOWN_PREFIX = "change-phone:resend-cooldown:";
  public static final String CHANGE_EMAIL_OTP_PREFIX = "change-email:otp:";
  public static final String CHANGE_EMAIL_SESSION_PREFIX = "change-email:session:";
  public static final String CHANGE_EMAIL_VERIFIED_PREFIX = "change-email:verified:";
  public static final String CHANGE_EMAIL_RESEND_COOLDOWN_PREFIX = "change-email:resend-cooldown:";
  public static final String FORGOT_PIN_OTP_PREFIX = "forgot-pin:otp:";
  public static final String FORGOT_PIN_SESSION_PREFIX = "forgot-pin:session:";
  public static final String FORGOT_PIN_VERIFIED_PREFIX = "forgot-pin:verified:";
  public static final String FORGOT_PIN_RESEND_COOLDOWN_PREFIX = "forgot-pin:resend-cooldown:";
  public static final String OTP_CACHE_PREFIX = "registration:otp:";
  public static final String EMAIL_OTP_CACHE_PREFIX = "registration:email-otp:";
  public static final String EXISTING_CUSTOMER_DATA_CACHE_PREFIX = "existing_customer:data:";
  public static final String EXISTING_CUSTOMER_PWD_CACHE_PREFIX = "existing_customer:pwd:";
  public static final String EXISTING_CUSTOMER_RESEND_COOLDOWN_PREFIX =
      "existing_customer:resend_cooldown:";
  public static final String BVN_DATA_CACHE_PREFIX = "registration:bvn:";
  public static final String BLACKLIST_TOKEN_PREFIX = "blacklist:token:";
  public static final String OTP_RESEND_COUNT_PREFIX = "otp:resend-count:";
  public static final String DEVICE_OTP_PREFIX = "device:otp:";
  public static final String ADDRESS_VERIFICATION_CACHE_KEY_PREFIX = "addr_verify:";
  public static final String PIN_AUTH_TOKEN_CACHE_PREFIX = "pin:auth:";
  public static final String USER_ACCOUNTS_CACHE = "userAccounts";
  public static final String CLOSURE_PENDING_CACHE_PREFIX = "account:closure:pending:";
  public static final long USER_ACCOUNTS_CACHE_TTL_HOURS = 24L;
  public static final String PIN_ATTEMPTS_CACHE_PREFIX = "pin:attempts:";
  public static final String PIN_LOCK_CACHE_PREFIX = "pin:locked:";
  public static final String LOGIN_ATTEMPTS_CACHE_PREFIX = "login:attempts:";
  public static final String LOGIN_COOLOFF_CACHE_PREFIX = "login:cooloff:";
  public static final String LOGIN_WARNED_CACHE_PREFIX = "login:warned:";
  public static final String LOGIN_LOCK_CACHE_PREFIX = "login:locked:";

  // ============= TTL VALUES (in seconds) =============
  public static final long OTP_TTL_SECONDS = 5 * 60; // 5 minutes
  public static final int MAX_OTP_RESENDS_PER_SESSION = 3;
  public static final long OTP_RESEND_COUNTER_TTL_SECONDS = 1800L; // 30 minutes
  public static final int MAX_FAILED_LOGIN_ATTEMPTS = 3;
  public static final long LOGIN_COOLOFF_DURATION_SECONDS = 900L; // 15 minutes
  public static final long LOGIN_WARNED_TTL_SECONDS = 4500L; // 15 min cooloff + 1 hr lock = 75 min
  public static final long ACCOUNT_LOCK_DURATION_SECONDS = 3600L; // 1 hour
  public static final int MAX_FAILED_PIN_ATTEMPTS = 3;
  public static final long PIN_ATTEMPTS_WINDOW_SECONDS = 900L; // 15 minutes
  public static final long PIN_LOCK_DURATION_SECONDS = 90L;
  public static final long BVN_DATA_TTL_SECONDS = 8 * 60;
  public static final long PASSWORD_RECOVERY_OTP_TTL_SECONDS = 300L; // 5 minutes
  public static final long PASSWORD_RECOVERY_SESSION_TTL_SECONDS = 600L; // 10 minutes
  public static final long PASSWORD_RECOVERY_RESEND_COOLDOWN_SECONDS = 60L; // 1 minute cooldown
  public static final long EXISTING_CUSTOMER_RESEND_COOLDOWN_SECONDS = 60L; // 1 minute cooldown
  public static final long PIN_AUTH_TOKEN_TTL_SECONDS = 180L; // TODO: revert to 45s after testing
  public static final long REFRESH_TOKEN_TTL_SECONDS = 3600L; // 1 hour
  public static final long BIOMETRIC_TOKEN_EXPIRY_DAYS =
      60L; // 60-day biometric credential lifetime
  public static final long CHANGE_PWD_OTP_TTL_SECONDS = 300L; // 5 minutes
  public static final long CHANGE_PWD_SESSION_TTL_SECONDS = 600L; // 10 minutes
  public static final long CHANGE_PWD_RESEND_COOLDOWN_SECONDS = 30L; // 30 seconds (matches UI)
  public static final long CHANGE_PIN_SESSION_TTL_SECONDS = 300L; // 5 minutes
  public static final long CHANGE_PHONE_OTP_TTL_SECONDS = 300L; // 5 minutes
  public static final long CHANGE_PHONE_SESSION_TTL_SECONDS = 600L; // 10 minutes
  public static final long CHANGE_PHONE_RESEND_COOLDOWN_SECONDS = 30L; // 30 seconds (matches UI)
  public static final long CHANGE_EMAIL_OTP_TTL_SECONDS = 300L; // 5 minutes
  public static final long CHANGE_EMAIL_SESSION_TTL_SECONDS = 600L; // 10 minutes
  public static final long CHANGE_EMAIL_RESEND_COOLDOWN_SECONDS = 30L; // 30 seconds (matches UI)
  public static final long FORGOT_PIN_OTP_TTL_SECONDS = 300L; // 5 minutes
  public static final long FORGOT_PIN_SESSION_TTL_SECONDS = 600L; // 10 minutes
  public static final long FORGOT_PIN_RESEND_COOLDOWN_SECONDS = 30L; // 30 seconds
  public static final long ADDRESS_VERIFICATION_CACHE_TTL_SECONDS = 86400L; // 24 hours

  // ============= VALIDATION & FORMAT =============
  // Session
  public static final int SESSION_TIMEOUT_MINUTES = 15;

  // OTP
  public static final int OTP_LENGTH = 6;

  // Phone Number
  public static final String PHONE_NUMBER_PREFIX = "+234";
  public static final String PHONE_NUMBER_REGEX = "^\\+?234[0-9]{10}$";

  // Password
  public static final int PASSWORD_MIN_LENGTH = 8;
  public static final String PASSWORD_PATTERN = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*]).*$";

  // Transaction PIN
  public static final int TRANSACTION_PIN_LENGTH = 4;
  public static final String PIN_PATTERN = "^[0-9]{4}$";

  // ============= SWAGGER / API DOCUMENTATION =============
  // Security Scheme
  public static final String SECURITY_SCHEME_BEARER = "Bearer Authentication";

  // Tags
  public static final String TAG_BENEFICIARIES = "Beneficiaries";
  public static final String TAG_AUTHENTICATION = "Authentication";
  public static final String TAG_REGISTRATION = "Registration";
  public static final String TAG_USER_MANAGEMENT = "User Management";
  public static final String TAG_TIER_UPGRADE = "Tier Upgrade";

  // Tag Descriptions
  public static final String TAG_BENEFICIARIES_DESCRIPTION =
      "Manage saved beneficiaries for transfers";
  public static final String TAG_AUTH_DESCRIPTION = "User authentication endpoints";
  public static final String TAG_REGISTRATION_DESCRIPTION =
      "User registration and onboarding endpoints";
  public static final String TAG_USER_MANAGEMENT_DESCRIPTION =
      "User profile and account management endpoints";
  public static final String TAG_TIER_UPGRADE_DESCRIPTION =
      "Account tier upgrade and identity verification endpoints";

  // Beneficiary Operations
  public static final String OP_ADD_BENEFICIARY_SUMMARY = "Add a beneficiary";
  public static final String OP_ADD_BENEFICIARY_DESCRIPTION =
      "Saves a new beneficiary to the authenticated user's account. "
          + "productType defaults to SAVINGS and currency defaults to NGN if not provided. "
          + "bankName defaults to FundQuest if not provided. "
          + "The same account number can be saved at different banks, but not twice at the same bank.";
  public static final String OP_DELETE_BENEFICIARY_SUMMARY = "Delete a beneficiary";
  public static final String OP_DELETE_BENEFICIARY_DESCRIPTION =
      "Soft-deletes a beneficiary. The record is retained internally but no longer visible. "
          + "The same account number can be re-added to the same bank after deletion.";
  public static final String OP_TOGGLE_FAVOURITE_SUMMARY = "Toggle beneficiary favourite";
  public static final String OP_TOGGLE_FAVOURITE_DESCRIPTION =
      "Marks or unmarks a beneficiary as a favourite. Each call toggles the current state.";
  public static final String OP_GET_BENEFICIARIES_SUMMARY = "List beneficiaries";
  public static final String OP_GET_BENEFICIARIES_DESCRIPTION =
      "Returns a paginated list of the authenticated user's beneficiaries in descending order. "
          + "Pass an optional 'search' parameter to filter across account name, account number, and bank name. "
          + "Page size is fixed at 10.";

  // Auth Operations
  public static final String OP_LOGIN_SUMMARY = "User login";
  public static final String OP_LOGIN_DESCRIPTION =
      "Authenticate user with phone number and password";

  public static final String OP_LOGOUT_SUMMARY = "User logout";
  public static final String OP_LOGOUT_DESCRIPTION =
      "Logout user and blacklist their current access token";

  public static final String OP_REFRESH_TOKEN_SUMMARY = "Refresh access token";
  public static final String OP_REFRESH_TOKEN_DESCRIPTION =
      "Exchange a valid refresh token for a new access token. The refresh token is rotated on each use.";
  public static final String MSG_TOKEN_REFRESHED = "Token refreshed successfully";
  public static final String MSG_TOKEN_REFRESHED_DESC = "Your session has been renewed";

  public static final String OP_DASHBOARD_ACCESS_SUMMARY =
      "Step 4: Choose to continue or access dashboard";
  public static final String OP_DASHBOARD_ACCESS_DESCRIPTION =
      "User decides to continue onboarding or access dashboard";

  public static final String OP_EMAIL_CAPTURE_SUMMARY = "Step 5: Capture email address";
  public static final String OP_EMAIL_CAPTURE_DESCRIPTION =
      "Captures the user's email and sends an OTP for verification";

  public static final String OP_VERIFY_EMAIL_OTP_SUMMARY = "Step 5b: Verify email OTP";
  public static final String OP_VERIFY_EMAIL_OTP_DESCRIPTION =
      "Verifies the OTP sent to the user's email address";

  public static final String OP_RESEND_EMAIL_OTP_SUMMARY = "Step 5c: Resend email OTP";
  public static final String OP_RESEND_EMAIL_OTP_DESCRIPTION =
      "Resends the OTP to the email already captured for this session. "
          + "Use when the user did not receive or the OTP expired";

  public static final String OP_PASSCODE_SETUP_SUMMARY = "Set up passcode login";
  public static final String OP_PASSCODE_SETUP_DESCRIPTION =
      "Sets a 6-digit numeric passcode for the authenticated user. "
          + "Once set, the user can log in using their identifier and passcode instead of password.";

  public static final String OP_VALIDATE_PIN_SUMMARY = "Validate transaction PIN";
  public static final String OP_VALIDATE_PIN_DESCRIPTION =
      "Validates the user's 4-digit transaction PIN or biometric token. "
          + "On success, returns a short-lived pinAuthToken (180 s) that the client must pass "
          + "when initiating a transfer. If a valid token already exists for the user it is "
          + "returned as-is to prevent token flooding.";
  public static final String OP_BIOMETRIC_SETUP_SUMMARY = "Set up biometric login";
  public static final String OP_BIOMETRIC_SETUP_DESCRIPTION =
      "Registers a biometric credential for the authenticated user's current device. "
          + "Returns a one-time biometric token the app must store in Keychain/Keystore. "
          + "Replaces any existing credential for this user.";

  public static final String OP_BIOMETRIC_LOGIN_SUMMARY = "Login with biometrics";
  public static final String OP_BIOMETRIC_LOGIN_DESCRIPTION =
      "Exchanges a valid biometric token (retrieved from device secure storage after biometric "
          + "verification) for an access token.";

  public static final String OP_BIOMETRIC_REVOKE_SUMMARY = "Revoke biometric login";
  public static final String OP_BIOMETRIC_REVOKE_DESCRIPTION =
      "Disables biometric login for the authenticated user across all devices.";

  public static final String OP_RESEND_PASSWORD_RECOVERY_OTP_SUMMARY =
      "Resend password recovery OTP";
  public static final String OP_RESEND_PASSWORD_RECOVERY_OTP_DESCRIPTION =
      "Resends the OTP for an active password recovery session. Subject to a 60-second cooldown per session.";

  public static final String OP_INITIATE_PASSWORD_RECOVERY_SUMMARY = "Initiate Password Recovery";
  public static final String OP_INITIATE_PASSWORD_RECOVERY_DESCRIPTION =
      "Send OTP to registered phone number for password recovery";

  public static final String OP_VERIFY_PASSWORD_RECOVERY_OTP_SUMMARY =
      "Verify Password Recovery OTP";
  public static final String OP_VERIFY_PASSWORD_RECOVERY_OTP_DESCRIPTION =
      "Verify OTP sent during password recovery";

  public static final String OP_RESET_PASSWORD_SUMMARY = "Reset Password";
  public static final String OP_RESET_PASSWORD_DESCRIPTION =
      "Reset user password after OTP verification";

  // Registration Operations
  public static final String OP_PHONE_NUMBER_SUMMARY = "Step 1: Phone number entry";
  public static final String OP_PHONE_NUMBER_DESCRIPTION =
      "Step 1: Enter phone number and receive OTP";

  public static final String OP_VERIFY_OTP_SUMMARY = "Step 2: OTP verification";
  public static final String OP_VERIFY_OTP_DESCRIPTION = "Step 2: Verify OTP sent to phone number";

  public static final String OP_RESEND_OTP_SUMMARY = "Resend OTP via alternative method";
  public static final String OP_RESEND_OTP_DESCRIPTION =
      "Resend OTP via SMS, WhatsApp, or Voice Call";

  public static final String OP_VERIFY_BVN_SUMMARY = "Step 3: BVN verification";
  public static final String OP_VERIFY_BVN_DESCRIPTION = "Verifies BVN";

  public static final String OP_CONFIRM_IDENTITY_SUMMARY = "Step 4: Identity confirmation";
  public static final String OP_CONFIRM_IDENTITY_DESCRIPTION = "Confirms identity";

  public static final String OP_ACCOUNT_PURPOSE_SUMMARY = "Step 2b: Select purpose of account";
  public static final String OP_ACCOUNT_PURPOSE_DESCRIPTION =
      "Record why the customer is opening an account. GOAL_VEST creates a GOAL_VEST account;"
          + " any other purpose creates a QUEST_PAY account";
  public static final String OP_PASSWORD_SETUP_SUMMARY = "Step 3: Set login password";
  public static final String OP_PASSWORD_SETUP_DESCRIPTION = "Set user login password";

  public static final String OP_IDENTITY_TYPE_SELECTION_SUMMARY =
      "Step 5: Select identity type (NIN/BVN)";
  public static final String OP_IDENTITY_TYPE_SELECTION_DESCRIPTION =
      "Select NIN or BVN for identity verification";

  public static final String OP_IDENTITY_VERIFICATION_SUMMARY = "Step 6: Verify identity (NIN/BVN)";
  public static final String OP_IDENTITY_VERIFICATION_DESCRIPTION =
      "Verify NIN or BVN and retrieve user details";

  public static final String OP_SELFIE_VERIFICATION_SUMMARY = "Step 7: Facial verification";
  public static final String OP_SELFIE_VERIFICATION_DESCRIPTION =
      "Verify user's face matches identity document";

  public static final String OP_TRANSACTION_PIN_SETUP_SUMMARY = "Step 8: Set transaction PIN";
  public static final String OP_TRANSACTION_PIN_SETUP_DESCRIPTION = "Set 4-digit transaction PIN";

  public static final String OP_ACCOUNT_CREATION_SUMMARY = "Step 9: Create account";
  public static final String OP_ACCOUNT_CREATION_DESCRIPTION =
      "Create user account and complete onboarding";

  public static final String OP_COMPLETE_REGISTRATION_SUMMARY = "Step 5: Complete registration";
  public static final String OP_COMPLETE_REGISTRATION_DESCRIPTION = "Sets password and PIN";

  public static final String OP_RESUME_ONBOARDING_SUMMARY = "Resume onboarding";
  public static final String OP_RESUME_ONBOARDING_DESCRIPTION =
      "Resume onboarding from where user left off after logging back in";

  public static final String OP_EXISTING_CUSTOMER_SUMMARY = "EC Step 1: Verify existing customer";
  public static final String OP_EXISTING_CUSTOMER_DESCRIPTION =
      "Looks up the account via the retail account service, creates a session, and sends an OTP "
          + "to the registered phone number. Rejects if the account is already onboarded.";

  public static final String OP_EXISTING_CUSTOMER_VERIFY_OTP_SUMMARY = "EC Step 2: Verify OTP";
  public static final String OP_EXISTING_CUSTOMER_VERIFY_OTP_DESCRIPTION =
      "Verifies the OTP sent to the registered phone number of the existing customer.";

  public static final String OP_EXISTING_CUSTOMER_PASSWORD_SETUP_SUMMARY =
      "EC Step 3: Set login password";
  public static final String OP_EXISTING_CUSTOMER_PASSWORD_SETUP_DESCRIPTION =
      "Sets the login password for the existing customer. Password is cached temporarily "
          + "and not persisted until the final step.";

  public static final String OP_EXISTING_CUSTOMER_TRANSACTION_PIN_SUMMARY =
      "EC Step 4: Set transaction PIN and complete onboarding";
  public static final String OP_EXISTING_CUSTOMER_TRANSACTION_PIN_DESCRIPTION =
      "Sets the transaction PIN and persists the user and account records. "
          + "Returns an access token on success. Account tier defaults to TIER_1.";
  public static final String OP_EXISTING_CUSTOMER_RESEND_OTP_SUMMARY =
      "EC Step 1b: Resend OTP to existing customer";
  public static final String OP_EXISTING_CUSTOMER_RESEND_OTP_DESCRIPTION =
      "Resends the OTP to the phone number of the existing customer. "
          + "Subject to a 60-second cooldown per session.";

  // Device Verification Operations
  public static final String OP_INITIATE_DEVICE_VERIFICATION_SUMMARY =
      "Initiate device verification";
  public static final String OP_INITIATE_DEVICE_VERIFICATION_DESCRIPTION =
      "Send OTP to registered phone number for device verification";

  public static final String OP_VERIFY_DEVICE_SUMMARY = "Verify new device";
  public static final String OP_VERIFY_DEVICE_DESCRIPTION =
      "Verify a new device using OTP sent to registered phone number";

  // User Management Operations
  public static final String OP_GET_PROFILE_SUMMARY = "Get user profile";
  public static final String OP_GET_PROFILE_DESCRIPTION =
      "Retrieve authenticated user's profile and account information";

  public static final String OP_GET_TIER_UPGRADE_STATUS_SUMMARY = "Get tier upgrade status";
  public static final String OP_GET_TIER_UPGRADE_STATUS_DESCRIPTION =
      "Returns BVN and NIN verification status for the authenticated user";

  public static final String OP_TIER_UPGRADE_VERIFY_IDENTITY_SUMMARY =
      "Verify identity for tier upgrade";
  public static final String OP_TIER_UPGRADE_VERIFY_IDENTITY_DESCRIPTION =
      "Verifies BVN or NIN against existing account details to unlock higher account tiers";

  // Tier Upgrade / Address Verification Operations
  public static final String OP_GET_ADDRESS_DOCUMENT_TYPES_SUMMARY = "Get address document types";
  public static final String OP_GET_ADDRESS_DOCUMENT_TYPES_DESCRIPTION =
      "Returns the list of supported address document types for tier upgrade";

  public static final String OP_GET_IDENTITY_DOCUMENT_TYPES_SUMMARY =
      "Get Tier 3 identity document types";
  public static final String OP_GET_IDENTITY_DOCUMENT_TYPES_DESCRIPTION =
      "Returns the list of supported identity document types for Tier 3 upgrade";

  public static final String OP_GET_STATES_SUMMARY = "Get Nigerian states";
  public static final String OP_GET_STATES_DESCRIPTION =
      "Returns list of all Nigerian states for address form";

  public static final String OP_GET_LGAS_SUMMARY = "Get LGAs for a state";
  public static final String OP_GET_LGAS_DESCRIPTION =
      "Returns list of LGAs for the specified state";

  public static final String OP_REVERSE_GEOCODE_SUMMARY = "Get address from coordinates";
  public static final String OP_REVERSE_GEOCODE_DESCRIPTION =
      "Returns a formatted address from latitude/longitude coordinates";

  public static final String OP_ADDRESS_SUGGEST_SUMMARY = "Suggest addresses from input";
  public static final String OP_ADDRESS_SUGGEST_DESCRIPTION =
      "Returns a list of address suggestions matching the given input text";

  public static final String OP_SUBMIT_ADDRESS_SUMMARY = "Submit address details";
  public static final String OP_SUBMIT_ADDRESS_DESCRIPTION =
      "Saves the user's address details for verification";

  public static final String OP_UPLOAD_ADDRESS_DOCUMENT_SUMMARY =
      "Upload address verification document";
  public static final String OP_UPLOAD_ADDRESS_DOCUMENT_DESCRIPTION =
      "Uploads document and associates it with the user's address record";

  public static final String OP_SUBMIT_ADDRESS_DOCUMENT_SUMMARY =
      "Submit address document for verification";
  public static final String OP_SUBMIT_ADDRESS_DOCUMENT_DESCRIPTION =
      "Triggers document verification and sets address status to PENDING_VERIFICATION";

  // ============= RESPONSE MESSAGES =============
  // Authentication
  public static final String MSG_LOGIN_SUCCESS = "Login successful";
  public static final String MSG_LOGIN_WELCOME = "Welcome back!";
  public static final String MSG_LOGOUT_SUCCESS = "Logout successful";
  public static final String MSG_LOGOUT_CONFIRMATION = "You have been logged out";
  public static final String MSG_PASSCODE_SETUP_SUCCESS = "Passcode set up successfully";
  public static final String MSG_PASSCODE_SETUP_SUCCESS_DESC =
      "You can now log in using your identifier and 6-digit passcode";

  public static final String MSG_PIN_VALIDATED = "Transaction PIN verified successfully";
  public static final String MSG_BIOMETRIC_SETUP_SUCCESS = "Biometric login enabled successfully";
  public static final String MSG_BIOMETRIC_SETUP_SUCCESS_DESC =
      "Store the returned token in your device's secure storage protected by biometric unlock";
  public static final String MSG_BIOMETRIC_LOGIN_SUCCESS = "Biometric login successful";
  public static final String MSG_BIOMETRIC_REVOKE_SUCCESS = "Biometric login disabled successfully";

  public static final String MSG_PASSWORD_RECOVERY_OTP_RESENT = "OTP resent successfully";
  public static final String MSG_PASSWORD_RECOVERY_OTP_RESENT_DESC =
      "A new OTP has been sent to your registered phone number";

  public static final String MSG_PASSWORD_RECOVERY_OTP_SENT =
      "Password recovery OTP sent successfully";
  public static final String MSG_PASSWORD_RECOVERY_OTP_SENT_DESC =
      "Please check your phone for the verification code";
  public static final String MSG_PASSWORD_RECOVERY_OTP_VERIFIED = "OTP verified successfully";
  public static final String MSG_PASSWORD_RECOVERY_OTP_VERIFIED_DESC =
      "You can now reset your password";
  public static final String MSG_PASSWORD_RESET_SUCCESS = "Password reset successful";
  public static final String MSG_PASSWORD_RESET_SUCCESS_DESC =
      "You can now login with your new password";

  // Device Verification
  public static final String MSG_NEW_DEVICE_DETECTED =
      "New device detected. Please verify your device.";
  public static final String MSG_CHOOSE_DEVICE_REGISTRATION =
      "Please choose how you want to register this device.";
  public static final String MSG_VERIFICATION_CODE_SENT = "Verification code sent";
  public static final String MSG_VERIFICATION_CODE_SENT_DESC =
      "A verification code has been sent to your registered phone number";
  public static final String MSG_DEVICE_VERIFIED = "Device verified successfully";
  public static final String MSG_ACCESS_ACCOUNT = "You can now access your account";

  // Registration / Onboarding
  public static final String MSG_OTP_SENT = "OTP sent successfully";
  public static final String SMS_OTP_TEXT =
      "Your FundQuest phone number verification code is %s. This code will expire in 5 minutes.";
  public static final String MSG_EMAIL_OTP_SENT = "OTP sent to your email address";
  public static final String MSG_EMAIL_OTP_RESENT = "OTP resent to your email address";
  public static final String MSG_EMAIL_OTP_VERIFIED = "Email verified successfully";
  public static final String MSG_OTP_VERIFIED = "OTP verified successfully";
  public static final String MSG_OTP_RESENT = "OTP resent successfully";
  public static final String MSG_BVN_VERIFIED = "BVN verified successfully";
  public static final String MSG_IDENTITY_CONFIRMED = "Identity confirmed successfully";
  public static final String MSG_ACCOUNT_PURPOSE_SAVED = "Account purpose saved";
  public static final String MSG_PASSWORD_SET = "Password set successfully";
  public static final String MSG_DASHBOARD_ACCESS_GRANTED = "Dashboard access granted";
  public static final String MSG_CONTINUE_ONBOARDING = "Continue with full onboarding";
  public static final String MSG_IDENTITY_TYPE_SELECTED = "Identity type selected successfully";
  public static final String MSG_IDENTITY_VERIFIED = "Identity verified successfully";
  public static final String MSG_SELFIE_VERIFIED = "Facial verification successful";
  public static final String MSG_TRANSACTION_PIN_SET = "Transaction PIN set successfully";
  public static final String MSG_ACCOUNT_CREATED = "Account created successfully";
  public static final String MSG_REGISTRATION_COMPLETE = "Registration completed successfully";
  public static final String MSG_WELCOME_FUNDQUEST = "Welcome to FundQuest!";
  public static final String MSG_ONBOARDING_RESUMED = "Onboarding resumed successfully";
  public static final String MSG_EXISTING_CUSTOMER_VERIFIED =
      "Account verified. OTP sent to your registered phone number";
  public static final String MSG_EXISTING_CUSTOMER_OTP_VERIFIED =
      "Phone number verified successfully";
  public static final String MSG_EXISTING_CUSTOMER_PASSWORD_SET = "Password set successfully";
  public static final String MSG_EXISTING_CUSTOMER_ACCOUNT_CREATED =
      "Account created successfully. Welcome to FundQuest!";
  public static final String MSG_EXISTING_CUSTOMER_OTP_RESENT = "OTP resent successfully";
  public static final String MSG_EXISTING_CUSTOMER_RESUME =
      "Your onboarding is incomplete. Please continue from where you left off";

  // Registration Redirect Targets
  public static final String REDIRECT_LOGIN = "LOGIN";
  public static final String REDIRECT_EXISTING_CUSTOMER_SIGNUP = "EXISTING_CUSTOMER_SIGNUP";

  // Beneficiaries
  public static final String MSG_BENEFICIARY_ADDED = "Beneficiary added successfully";
  public static final String MSG_BENEFICIARY_ADDED_DESC =
      "Beneficiary has been saved to your account";
  public static final String MSG_BENEFICIARY_DELETED = "Beneficiary deleted successfully";
  public static final String MSG_BENEFICIARY_FAVOURITE_TOGGLED =
      "Beneficiary favourite status updated";
  public static final String MSG_BENEFICIARIES_RETRIEVED = "Beneficiaries retrieved successfully";
  public static final String MSG_BENEFICIARIES_RETRIEVED_DESC = "Your saved beneficiaries";

  // User Management
  public static final String MSG_PROFILE_RETRIEVED = "Profile retrieved successfully";
  public static final String MSG_PROFILE_RETRIEVED_DESC = "User profile and account details";
  public static final String MSG_NOTIFICATION_PREFERENCES_UPDATED =
      "Notification preferences updated successfully";

  // Change Password
  public static final String MSG_CHANGE_PWD_OTP_SENT =
      "Verification code sent to your phone number";
  public static final String MSG_CHANGE_PWD_OTP_VERIFIED = "Phone number verified successfully";
  public static final String MSG_CHANGE_PWD_OTP_RESENT = "Verification code resent successfully";
  public static final String MSG_CHANGE_PWD_SUCCESS = "Password changed successfully";
  public static final String MSG_CHANGE_PWD_SUCCESS_DESC =
      "Your password has been changed. You will be logged out for security reasons.";

  // Change PIN
  public static final String MSG_CHANGE_PIN_OLD_VERIFIED = "PIN verified successfully";
  public static final String MSG_CHANGE_PIN_SUCCESS = "Transaction PIN changed successfully";
  public static final String MSG_CHANGE_PIN_SUCCESS_DESC =
      "Your transaction PIN has been changed. You will be logged out for security reasons.";

  // Forgot PIN
  public static final String MSG_FORGOT_PIN_OTP_SENT = "Verification code sent successfully";
  public static final String MSG_FORGOT_PIN_OTP_VERIFIED = "Verification code confirmed";
  public static final String MSG_FORGOT_PIN_OTP_RESENT = "Verification code resent successfully";
  public static final String MSG_FORGOT_PIN_SUCCESS = "Transaction PIN reset successfully";
  public static final String MSG_FORGOT_PIN_SUCCESS_DESC =
      "Your transaction PIN has been reset. You will be logged out for security reasons.";

  // Change Email
  public static final String MSG_CHANGE_EMAIL_OTP_SENT =
      "Verification code sent to your new email address";
  public static final String MSG_CHANGE_EMAIL_OTP_VERIFIED = "Email address verified successfully";
  public static final String MSG_CHANGE_EMAIL_OTP_RESENT = "Verification code resent successfully";
  public static final String MSG_CHANGE_EMAIL_SUCCESS = "Email address updated successfully";
  public static final String MSG_CHANGE_EMAIL_SUCCESS_DESC =
      "Your email address has been successfully changed.";

  // Change Phone
  public static final String MSG_CHANGE_PHONE_OTP_SENT =
      "Verification code sent to your new phone number";
  public static final String MSG_CHANGE_PHONE_OTP_VERIFIED = "Phone number verified successfully";
  public static final String MSG_CHANGE_PHONE_OTP_RESENT = "Verification code resent successfully";
  public static final String MSG_CHANGE_PHONE_SUCCESS = "Phone number updated successfully";
  public static final String MSG_CHANGE_PHONE_SUCCESS_DESC =
      "Your phone number has been successfully changed.";

  // Location
  public static final String MSG_LOCATION_CONSENT_UPDATED = "Location consent updated successfully";
  public static final String MSG_LOCATION_CONSENT_UPDATED_DESC = "User location consent preference";
  public static final String MSG_LOCATION_CAPTURED = "Location captured successfully";
  public static final String MSG_LOCATION_CAPTURED_DESC = "Location recorded and address resolved";
  public static final String OP_LOCATION_CONSENT_SUMMARY = "Update location consent";
  public static final String OP_LOCATION_CONSENT_DESCRIPTION =
      "Grant or revoke user consent for location access and tracking";
  public static final String OP_LOCATION_CAPTURE_SUMMARY = "Capture current location";
  public static final String OP_LOCATION_CAPTURE_DESCRIPTION =
      "Records the user's current location. Requires location consent to be granted.";
  public static final String MSG_TIER_UPGRADE_STATUS_RETRIEVED =
      "Tier upgrade status retrieved successfully";
  public static final String MSG_TIER_UPGRADE_STATUS_RETRIEVED_DESC =
      "BVN and NIN verification status for the user";

  // Tier Upgrade / Address Verification
  public static final String MSG_ADDRESS_DOCUMENT_TYPES_RETRIEVED =
      "Address document types retrieved successfully";
  public static final String MSG_IDENTITY_DOCUMENT_TYPES_RETRIEVED =
      "Identity document types retrieved successfully";
  public static final String MSG_STATES_RETRIEVED = "States retrieved successfully";
  public static final String MSG_LGAS_RETRIEVED = "LGAs retrieved successfully";
  public static final String MSG_ADDRESS_FETCHED = "Address fetched successfully";
  public static final String MSG_ADDRESS_SUGGESTIONS_FETCHED =
      "Address suggestions fetched successfully";
  public static final String MSG_ADDRESS_SUBMITTED = "Address submitted successfully";

  // Investment - Deal Approval
  public static final String DEAL_APPROVAL_STATUS_ID = "2";
  public static final String DEAL_APPROVAL_COMMENT = "This request is approved";
  public static final String CBA_RESPONSE_STATUS_SUCCESS = "SUCCESS";

  // Backoffice Base Paths
  public static final String BACKOFFICE_BASE_PATH = API_VERSION_V1 + "/backoffice";
  public static final String BACKOFFICE_PRODUCT_CONFIG_BASE_PATH =
      BACKOFFICE_BASE_PATH + "/investments/product-config";
  // Backoffice Tags
  public static final String TAG_BACKOFFICE_PRODUCT_CONFIG = "Backoffice - Product Config";
  public static final String TAG_BACKOFFICE_PRODUCT_CONFIG_DESCRIPTION =
      "Admin endpoints for managing fixed deposit product configurations";

  // Backoffice Product Config Operations
  public static final String OP_PRODUCT_CONFIG_LIST_SUMMARY = "List all product configs";
  public static final String OP_PRODUCT_CONFIG_LIST_DESCRIPTION =
      "Returns all non-deleted fixed deposit product configurations including inactive ones";
  public static final String OP_PRODUCT_CONFIG_GET_SUMMARY = "Get product config by ID";
  public static final String OP_PRODUCT_CONFIG_GET_DESCRIPTION =
      "Returns a single product config record by its ID";
  public static final String OP_PRODUCT_CONFIG_CREATE_SUMMARY = "Create product config";
  public static final String OP_PRODUCT_CONFIG_CREATE_DESCRIPTION =
      "Creates a new fixed deposit product configuration";
  public static final String OP_PRODUCT_CONFIG_UPDATE_SUMMARY = "Update product config";
  public static final String OP_PRODUCT_CONFIG_UPDATE_DESCRIPTION =
      "Updates an existing fixed deposit product configuration by ID";

  // Backoffice Product Config Messages
  public static final String MSG_PRODUCT_CONFIG_LIST = "Product configurations retrieved";
  public static final String MSG_PRODUCT_CONFIG_RETRIEVED = "Product configuration retrieved";
  public static final String MSG_PRODUCT_CONFIG_CREATED =
      "Product configuration created successfully";
  public static final String MSG_PRODUCT_CONFIG_UPDATED =
      "Product configuration updated successfully";

  // Investment Endpoints
  public static final String INVESTMENT_TENORS_ENDPOINT = "/tenors";
  public static final String INVESTMENT_PAYMENT_FREQUENCIES_ENDPOINT = "/payment-frequencies";
  public static final String INVESTMENT_PREVIEW_ENDPOINT = "/preview";
  public static final String INVESTMENT_SUBMIT_ENDPOINT = "/submit";
  public static final String INVESTMENT_DASHBOARD_ENDPOINT = "/dashboard";
  public static final String INVESTMENT_PORTFOLIO_ENDPOINT = "/portfolio";
  public static final String INVESTMENT_TOP_UP_PREVIEW_ENDPOINT = "/top-up/preview";
  public static final String INVESTMENT_TOP_UP_SUBMIT_ENDPOINT = "/top-up/submit";
  public static final String INVESTMENT_PARTIAL_LIQUIDATION_PREVIEW_ENDPOINT =
      "/partial-liquidation/preview";
  public static final String INVESTMENT_PARTIAL_LIQUIDATION_SUBMIT_ENDPOINT =
      "/partial-liquidation/submit";
  public static final String INVESTMENT_FULL_LIQUIDATION_PREVIEW_ENDPOINT =
      "/full-liquidation/preview";
  public static final String INVESTMENT_FULL_LIQUIDATION_SUBMIT_ENDPOINT =
      "/full-liquidation/submit";
  public static final String INVESTMENT_DETAIL_ENDPOINT = "/{id}";
  public static final String INVESTMENT_BREAKDOWN_ENDPOINT = "/{id}/interest-breakdown";
  public static final String INVESTMENT_CHART_ENDPOINT = "/{id}/chart";
  public static final String INVESTMENT_ACTIVITIES_ENDPOINT = "/{id}/activities";
  public static final String INVESTMENT_STATEMENT_ENDPOINT = "/{id}/statement";
  public static final String OP_INVESTMENT_STATEMENT_SUMMARY = "Request an investment statement";
  public static final String OP_INVESTMENT_STATEMENT_DESCRIPTION =
      "Builds a statement of contributions, top-ups, monthly earnings, withdrawals and liquidation for the investment over the given date range and emails it to the authenticated user.";
  public static final String MSG_INVESTMENT_STATEMENT = "Investment statement sent to your email";
  public static final String INVESTMENT_PORTFOLIO_CHART_ENDPOINT = "/portfolio/chart";
  public static final String INVESTMENT_RENAME_ENDPOINT = "/{id}/plan-name";
  public static final String INVESTMENT_MAX_WITHDRAWAL_ENDPOINT = "/{id}/max-withdrawal";

  // Investment Tags
  public static final String TAG_INVESTMENT = "Fixed Deposit";
  public static final String TAG_INVESTMENT_DESCRIPTION =
      "Fixed deposit and money market investment endpoints";

  // Investment Operations
  public static final String OP_INVESTMENT_TENORS_SUMMARY = "Available investment tenors";
  public static final String OP_INVESTMENT_TENORS_DESCRIPTION =
      "Returns the list of active fixed deposit tenors with their interest rates and minimum amounts. "
          + "Use this to populate the tenor selection screen before the user creates an investment.";
  public static final String MSG_INVESTMENT_TENORS = "Investment tenors retrieved";
  public static final String MSG_INVESTMENT_TENORS_DESC =
      "Select a tenor to proceed with your investment";
  public static final String OP_INVESTMENT_PAYMENT_FREQUENCIES_SUMMARY =
      "Available interest payment frequencies";
  public static final String OP_INVESTMENT_PAYMENT_FREQUENCIES_DESCRIPTION =
      "Returns the list of interest payment frequency options available for the Stable Fund product. "
          + "The customer selects how often they want their interest credited to their settlement account.";
  public static final String MSG_INVESTMENT_PAYMENT_FREQUENCIES = "Payment frequencies retrieved";

  public static final String OP_INVESTMENT_PREVIEW_SUMMARY = "Preview investment";
  public static final String OP_INVESTMENT_PREVIEW_DESCRIPTION =
      "Computes projected interest and maturity amount for the given amount and tenure. "
          + "Returns a tamper-proof reference token that must be passed on submit.";
  public static final String OP_INVESTMENT_SUBMIT_SUMMARY = "Submit investment";
  public static final String OP_INVESTMENT_SUBMIT_DESCRIPTION =
      "Creates the fixed deposit deal in the core banking system. "
          + "Requires the reference token returned by the preview step.";
  public static final String OP_INVESTMENT_DASHBOARD_SUMMARY = "Investment dashboard";
  public static final String OP_INVESTMENT_DASHBOARD_DESCRIPTION =
      "Returns a summary of all the authenticated user's investments.";
  public static final String OP_INVESTMENT_DETAIL_SUMMARY = "Investment detail";
  public static final String OP_INVESTMENT_DETAIL_DESCRIPTION =
      "Returns full detail for a single investment by ID.";
  public static final String OP_INVESTMENT_BREAKDOWN_SUMMARY = "Interest breakdown";
  public static final String OP_INVESTMENT_BREAKDOWN_DESCRIPTION =
      "Returns daily accrual records for the investment. "
          + "Pass ?range=7d, 30d, or 90d to filter; defaults to 30d.";
  public static final String OP_INVESTMENT_CHART_SUMMARY = "Interest growth chart";
  public static final String OP_INVESTMENT_CHART_DESCRIPTION =
      "Returns running-total data points for charting interest growth over time.";
  public static final String OP_INVESTMENT_ACTIVITIES_SUMMARY = "Investment activities";
  public static final String OP_INVESTMENT_ACTIVITIES_DESCRIPTION =
      "Returns earnings and missed contributions for the investment, newest first.";
  public static final String OP_INVESTMENT_PORTFOLIO_SUMMARY = "Portfolio balance";
  public static final String OP_INVESTMENT_PORTFOLIO_DESCRIPTION =
      "Returns total principal and accrued interest across all the user's investments";
  public static final String OP_INVESTMENT_PORTFOLIO_CHART_SUMMARY = "Portfolio growth chart";
  public static final String OP_INVESTMENT_PORTFOLIO_CHART_DESCRIPTION =
      "Returns time-series portfolio value data points for charting. "
          + "Supported ranges: 1D (daily, 7-day window), 1W (weekly, 2-month window), "
          + "1M (monthly, 12-month window), 3M (quarterly, 2-year window), "
          + "6M (semi-annual, 3-year window), 1Y (annual, 5-year window). Defaults to 1W.";
  public static final String OP_INVESTMENT_TOP_UP_PREVIEW_SUMMARY = "Preview investment top-up";
  public static final String OP_INVESTMENT_TOP_UP_PREVIEW_DESCRIPTION =
      "Computes projected interest on the additional amount for the remaining tenor. "
          + "Returns a tamper-proof reference token that must be passed on top-up submit.";
  public static final String OP_INVESTMENT_TOP_UP_SUBMIT_SUMMARY = "Submit investment top-up";
  public static final String OP_INVESTMENT_TOP_UP_SUBMIT_DESCRIPTION =
      "Adds the additional amount to the investment principal. "
          + "Requires the reference token returned by the top-up preview step.";

  // Investment Messages
  public static final String MSG_INVESTMENT_PREVIEW = "Investment preview computed";
  public static final String MSG_INVESTMENT_PREVIEW_DESC =
      "Review the projections and submit using the returned reference token";
  public static final String MSG_INVESTMENT_SUBMITTED = "Investment created successfully";
  public static final String MSG_INVESTMENT_SUBMITTED_DESC =
      "Your fixed deposit is pending approval from the bank";
  public static final String MSG_INVESTMENT_DASHBOARD = "Investment dashboard retrieved";
  public static final String MSG_INVESTMENT_PORTFOLIO = "Portfolio balance retrieved";
  public static final String MSG_INVESTMENT_TOP_UP_PREVIEW = "Top-up preview computed";
  public static final String MSG_INVESTMENT_TOP_UP_PREVIEW_DESC =
      "Review the top-up projection and confirm using the returned reference token";
  public static final String MSG_INVESTMENT_TOP_UP_SUBMITTED = "Top-up applied successfully";
  public static final String MSG_INVESTMENT_TOP_UP_SUBMITTED_DESC =
      "Your investment principal has been updated";
  public static final String MSG_INVESTMENT_DETAIL = "Investment detail retrieved";
  public static final String MSG_INVESTMENT_BREAKDOWN = "Interest breakdown retrieved";
  public static final String MSG_INVESTMENT_CHART = "Chart data retrieved";
  public static final String MSG_INVESTMENT_ACTIVITIES = "Investment activities retrieved";
  public static final String MSG_INVESTMENT_PORTFOLIO_CHART = "Portfolio chart data retrieved";
  public static final String OP_INVESTMENT_RENAME_SUMMARY = "Update investment plan name or emoji";
  public static final String OP_INVESTMENT_RENAME_DESCRIPTION =
      "Updates the plan name and/or emoji of an investment. Both fields are optional; "
          + "supply only the ones you want to change. Only the owner can update their investment.";
  public static final String MSG_INVESTMENT_RENAMED = "Investment plan updated successfully";
  public static final String OP_INVESTMENT_MAX_WITHDRAWAL_SUMMARY =
      "Maximum partial withdrawal amount";
  public static final String OP_INVESTMENT_MAX_WITHDRAWAL_DESCRIPTION =
      "Returns the maximum amount that can be partially withdrawn from an active investment. "
          + "The value is the current principal minus the product minimum balance requirement.";
  public static final String MSG_INVESTMENT_MAX_WITHDRAWAL = "Maximum withdrawal amount retrieved";
  public static final String OP_INVESTMENT_PARTIAL_LIQUIDATION_PREVIEW_SUMMARY =
      "Preview partial liquidation";
  public static final String OP_INVESTMENT_PARTIAL_LIQUIDATION_PREVIEW_DESCRIPTION =
      "Compute the outcome of a partial liquidation before confirming";
  public static final String OP_INVESTMENT_PARTIAL_LIQUIDATION_SUBMIT_SUMMARY =
      "Submit partial liquidation";
  public static final String OP_INVESTMENT_PARTIAL_LIQUIDATION_SUBMIT_DESCRIPTION =
      "Request a partial liquidation, executed once backoffice approves it";
  public static final String OP_INVESTMENT_FULL_LIQUIDATION_PREVIEW_SUMMARY =
      "Preview full liquidation";
  public static final String OP_INVESTMENT_FULL_LIQUIDATION_PREVIEW_DESCRIPTION =
      "Compute the payout for a full early liquidation before confirming";
  public static final String OP_INVESTMENT_FULL_LIQUIDATION_SUBMIT_SUMMARY =
      "Submit full liquidation";
  public static final String OP_INVESTMENT_FULL_LIQUIDATION_SUBMIT_DESCRIPTION =
      "Request a full early liquidation, executed once backoffice approves it";
  public static final String MSG_INVESTMENT_PARTIAL_LIQUIDATION_PREVIEW =
      "Partial liquidation preview computed";
  public static final String MSG_INVESTMENT_PARTIAL_LIQUIDATION_PREVIEW_DESC =
      "Review the projection and confirm using the returned reference token";
  public static final String MSG_INVESTMENT_PARTIAL_LIQUIDATION_SUBMITTED =
      "Partial liquidation submitted";
  public static final String MSG_INVESTMENT_PARTIAL_LIQUIDATION_SUBMITTED_DESC =
      "Your partial liquidation is pending approval";
  public static final String MSG_INVESTMENT_FULL_LIQUIDATION_PREVIEW =
      "Full liquidation preview computed";
  public static final String MSG_INVESTMENT_FULL_LIQUIDATION_PREVIEW_DESC =
      "Review the net payout and confirm using the returned reference token";
  public static final String MSG_INVESTMENT_FULL_LIQUIDATION_SUBMITTED =
      "Full liquidation submitted";
  public static final String MSG_INVESTMENT_FULL_LIQUIDATION_SUBMITTED_DESC =
      "Your full liquidation is pending approval";

  // ============= RATE LIMITER NAMES =============
  // Auth
  public static final String RATE_LIMITER_LOGIN = "login";
  public static final String RATE_LIMITER_LOGOUT = "logout";
  public static final String RATE_LIMITER_DASHBOARD_ACCESS = "dashboard-access";
  public static final String RATE_LIMITER_INITIATE_PASSWORD_RECOVERY = "initiate-password-recovery";
  public static final String RATE_LIMITER_RESEND_PASSWORD_RECOVERY_OTP =
      "resend-password-recovery-otp";
  public static final String RATE_LIMITER_PASSCODE_SETUP = "passcode-setup";
  public static final String RATE_LIMITER_VALIDATE_PIN = "validate-pin";

  public static final String RATE_LIMITER_BIOMETRIC_SETUP = "biometric-setup";
  public static final String RATE_LIMITER_BIOMETRIC_LOGIN = "biometric-login";
  public static final String RATE_LIMITER_BIOMETRIC_REVOKE = "biometric-revoke";
  public static final String RATE_LIMITER_VERIFY_PASSWORD_RECOVERY_OTP =
      "verify-password-recoveryOtp";
  public static final String RATE_LIMITER_RESET_PASSWORD = "reset-password";

  // Registration / Onboarding
  public static final String RATE_LIMITER_INITIATE_REGISTRATION = "initiate-registration";
  public static final String RATE_LIMITER_VERIFY_OTP = "verify-otp";
  public static final String RATE_LIMITER_RESEND_OTP = "resend-otp";
  public static final String RATE_LIMITER_EMAIL_CAPTURE = "email-capture";
  public static final String RATE_LIMITER_VERIFY_EMAIL_OTP = "verify-email-otp";
  public static final String RATE_LIMITER_RESEND_EMAIL_OTP = "resend-email-otp";
  public static final String RATE_LIMITER_VERIFY_BVN = "verify-bvn";
  public static final String RATE_LIMITER_PASSWORD_SETUP = "password-setup";
  public static final String RATE_LIMITER_IDENTITY_TYPE_SELECTION = "identity-type-selection";
  public static final String RATE_LIMITER_IDENTITY_VERIFICATION = "identity-verification";
  public static final String RATE_LIMITER_SELFIE_VERIFICATION = "selfie-verification";
  public static final String RATE_LIMITER_TRANSACTION_PIN_SETUP = "transaction-pin-setup";
  public static final String RATE_LIMITER_ACCOUNT_CREATION = "account-creation";
  public static final String RATE_LIMITER_COMPLETE_REGISTRATION = "complete-registration";
  public static final String RATE_LIMITER_RESUME_ONBOARDING = "resume-onboarding";
  public static final String RATE_LIMITER_EXISTING_CUSTOMER = "existing-customer";
  public static final String RATE_LIMITER_EXISTING_CUSTOMER_VERIFY_OTP =
      "existing-customer-verify-otp";
  public static final String RATE_LIMITER_EXISTING_CUSTOMER_PASSWORD_SETUP =
      "existing-customer-password-setup";
  public static final String RATE_LIMITER_EXISTING_CUSTOMER_TRANSACTION_PIN =
      "existing-customer-transaction-pin";
  public static final String RATE_LIMITER_EXISTING_CUSTOMER_RESEND_OTP =
      "existing-customer-resend-otp";

  // Device Verification
  public static final String RATE_LIMITER_INITIATE_DEVICE_VERIFICATION =
      "initiateDeviceVerification";
  public static final String RATE_LIMITER_VERIFY_DEVICE = "verifyDevice";

  // Beneficiaries
  public static final String RATE_LIMITER_ADD_BENEFICIARY = "add-beneficiary";

  // User Management
  public static final String RATE_LIMITER_GET_PROFILE = "get-profile";
  public static final String RATE_LIMITER_TIER_UPGRADE_VERIFY_IDENTITY =
      "tier-upgrade-verify-identity";
  public static final String RATE_LIMITER_REVERSE_GEOCODE = "reverse-geocode";
  public static final String RATE_LIMITER_ADDRESS_SUGGEST = "address-suggest";
  public static final String RATE_LIMITER_SUBMIT_ADDRESS = "submit-address";
  public static final String RATE_LIMITER_CHANGE_ADDRESS = "change-address";
  public static final String RATE_LIMITER_CHANGE_ADDRESS_DOCUMENT = "change-address-document";
  public static final String RATE_LIMITER_UPLOAD_ADDRESS_DOCUMENT = "upload-address-document";
  public static final String RATE_LIMITER_SUBMIT_ADDRESS_DOCUMENT = "submit-address-document";
  public static final String RATE_LIMITER_TIER_UPGRADE_IDENTITY_CONSENT =
      "tier-upgrade-identity-consent";

  // Identity Consent
  public static final String RATE_LIMITER_IDENTITY_CONSENT = "identity-consent";
  public static final String RATE_LIMITER_ACCOUNT_OPENING_CONSENT = "account-opening-consent";

  // Tier 3
  public static final String RATE_LIMITER_TIER3_IDENTITY_UPLOAD = "tier3-identity-upload";
  public static final String RATE_LIMITER_TIER3_IDENTITY_SUBMIT = "tier3-identity-submit";
  public static final String RATE_LIMITER_TIER3_NEXT_OF_KIN_SUBMIT = "tier3-next-of-kin-submit";
  public static final String RATE_LIMITER_REFRESH_TOKEN = "refresh-token";

  // ============= IDENTITY CONSENT SWAGGER OPERATIONS =============
  public static final String OP_ACCOUNT_OPENING_CONSENT_SUMMARY = "Record account opening consent";
  public static final String OP_ACCOUNT_OPENING_CONSENT_DESCRIPTION =
      "Records the user's consent to open a retail account with FundQuest Finance Company Limited. "
          + "Persists consent on the user record and publishes an event to the backoffice via Kafka. "
          + "Called after selfie verification is completed.";
  public static final String MSG_ACCOUNT_OPENING_CONSENT_RECORDED =
      "Account opening consent recorded successfully";

  public static final String OP_TIER_UPGRADE_IDENTITY_CONSENT_SUMMARY =
      "Record identity consent (authenticated)";
  public static final String OP_TIER_UPGRADE_IDENTITY_CONSENT_DESCRIPTION =
      "Records the authenticated user's consent to use their BVN or NIN for identity verification. "
          + "User is resolved from the security context — no sessionReference needed. "
          + "Set bvnConsent=true for BVN consent or ninConsent=true for NIN consent.";

  public static final String OP_IDENTITY_CONSENT_SUMMARY = "Record identity consent";
  public static final String OP_IDENTITY_CONSENT_DESCRIPTION =
      "Records the user's consent to use their BVN or NIN for identity verification. "
          + "Publishes a consent event to the backoffice via Kafka. "
          + "Set bvnConsent=true for BVN consent or ninConsent=true for NIN consent.";

  public static final String MSG_IDENTITY_CONSENT_RECORDED = "Consent recorded successfully";

  public static final String IDENTITY_TYPE_BVN_FULL = "Bank Verification Number (BVN)";
  public static final String IDENTITY_TYPE_NIN_FULL = "National Identification Number (NIN)";

  public static final String ACCOUNT_OPENING_CONSENT_TEXT_TEMPLATE =
      "I, %s, hereby consent to open a personal (retail) account with FundQuest Finance Company"
          + " Limited. I confirm that all information and documents provided by me for the purpose"
          + " of opening and operating this account are true, complete, and accurate to the best of"
          + " my knowledge. I authorize FundQuest Finance Company Limited to verify, validate, and"
          + " authenticate any information supplied as part of the account opening process,"
          + " including through relevant regulatory, identity verification, and compliance channels"
          + " where required. I acknowledge and agree that FundQuest Finance Company Limited"
          + " reserves the right to decline my application or restrict or close my account if any"
          + " information provided is found to be false, incomplete, misleading, or inconsistent"
          + " with applicable laws and regulations.\n\nDisclaimer Clause\n\nFundQuest Finance"
          + " Company Limited shall not be liable for any delay, inability, or refusal to open a"
          + " personal account arising from incomplete, inaccurate, or unverifiable information"
          + " provided by the customer. Notwithstanding the foregoing, the Bank shall exercise due"
          + " care to protect all personal data provided and shall process such data strictly for"
          + " the purposes of account opening, account management, and compliance with applicable"
          + " laws and regulatory requirements.";

  public static final String IDENTITY_CONSENT_TEXT_TEMPLATE =
      "I, %s, hereby agree to submit my %s, being biometric information, to FundQuest Finance"
          + " Company Limited or its duly authorized agents as may be required for account opening,"
          + " maintenance, and operational purposes. This is to enhance the security of my account"
          + " and transactions from time to time.\nI hereby give consent for FundQuest Finance"
          + " Company Limited to securely store, process, and transmit my biometric data solely for"
          + " the purpose of operating and managing my bank account. I understand that biometric"
          + " data refers to unique physiological or behavioral characteristics such as"
          + " fingerprints, iris scans, hand scans, facial recognition, and voice recognition,"
          + " which are used to positively identify an individual. This consent shall extend to"
          + " FundQuest Finance Company Limited, its successors-in-title, and assigns.";

  // ============= TIER 3 SWAGGER OPERATIONS =============
  public static final String OP_TIER3_UPLOAD_IDENTITY_DOCUMENT_SUMMARY =
      "Upload Tier 3 identity document";
  public static final String OP_TIER3_UPLOAD_IDENTITY_DOCUMENT_DESCRIPTION =
      "Uploads an identity document image and stores the file URL for the Tier 3 upgrade submission";
  public static final String OP_TIER3_SUBMIT_IDENTITY_SUMMARY = "Submit Tier 3 identity details";
  public static final String OP_TIER3_SUBMIT_IDENTITY_DESCRIPTION =
      "Submits politician status, identity document details, and dates. "
          + "Triggers document analysis, validates name match, and persists on success";
  public static final String OP_TIER3_SUBMIT_NEXT_OF_KIN_SUMMARY = "Submit next of kin details";
  public static final String OP_TIER3_SUBMIT_NEXT_OF_KIN_DESCRIPTION =
      "Saves next of kin information and upgrades the account to TIER_3 upon success";

  // ============= TIER 3 RESPONSE MESSAGES =============
  public static final String MSG_TIER3_IDENTITY_DOCUMENT_UPLOADED =
      "Identity document uploaded successfully";
  public static final String MSG_TIER3_IDENTITY_SUBMITTED =
      "Identity document verified and submitted successfully";
  public static final String MSG_TIER3_NEXT_OF_KIN_SUBMITTED =
      "Next of kin details saved successfully. Your account has been upgraded to Tier 3";

  // ============= ACCOUNT BASE PATHS =============
  public static final String ACCOUNT_BASE_PATH = API_VERSION_V1 + "/users/accounts";
  public static final String ACCOUNT_STATEMENT_ENDPOINT = "/statement";
  public static final String ACCOUNT_GOALVEST_ENDPOINT = "/goalvest";
  public static final String ACCOUNT_GOALVEST_CLOSURE_ENDPOINT = "/goalvest/closure-request";
  public static final String OP_GOALVEST_CLOSURE_SUMMARY = "Request closure of a GoalVest account";
  public static final String OP_GOALVEST_CLOSURE_DESCRIPTION =
      "Submits a request to close the authenticated user's GoalVest account. The account stays active until the closure is processed.";
  public static final String MSG_GOALVEST_CLOSURE_REQUESTED =
      "GoalVest account closure request submitted successfully";
  public static final String ACCOUNT_QUESTPAY_ENDPOINT = "/questpay";
  public static final String OP_QUESTPAY_SUMMARY = "Request a QuestPay account";
  public static final String OP_QUESTPAY_DESCRIPTION =
      "Requests creation of a QuestPay account for the authenticated user. Requires a valid PIN auth token. The account is created asynchronously by the account service.";
  public static final String MSG_QUESTPAY_REQUESTED =
      "QuestPay account request submitted successfully";
  public static final String ACCOUNT_QUESTPAY_CLOSURE_ENDPOINT = "/questpay/closure-request";
  public static final String OP_QUESTPAY_CLOSURE_SUMMARY = "Request closure of a QuestPay account";
  public static final String OP_QUESTPAY_CLOSURE_DESCRIPTION =
      "Submits a request to close the authenticated user's QuestPay account. The account stays active until the closure is processed.";
  public static final String MSG_QUESTPAY_CLOSURE_REQUESTED =
      "QuestPay account closure request submitted successfully";
  public static final String ACCOUNT_GOALVEST_PROTECTION_ENDPOINT = "/goalvest/protection";
  public static final String OP_GOALVEST_PROTECTION_SUMMARY =
      "Turn GoalVest account protection on or off";
  public static final String OP_GOALVEST_PROTECTION_DESCRIPTION =
      "Submits a request to enable or disable account protection on the authenticated user's GoalVest account, with an optional reason. A start and end date (yyyy-MM-dd) are required when enabling. Requires a valid PIN auth token. The change applies once the account service confirms it.";
  public static final String MSG_GOALVEST_PROTECTION_REQUESTED =
      "GoalVest account protection update submitted successfully";
  public static final String OP_GOALVEST_SUMMARY = "Request a GoalVest account";
  public static final String OP_GOALVEST_DESCRIPTION =
      "Requests creation of a GoalVest account for the authenticated user, with optional purpose and account protection date range. Requires a valid PIN auth token. The account is created asynchronously by the account service.";
  public static final String MSG_GOALVEST_REQUESTED =
      "GoalVest account request submitted successfully";

  // Account Statement Tags & Operations
  public static final String TAG_ACCOUNT = "Account";
  public static final String TAG_ACCOUNT_DESCRIPTION =
      "Account information and statement endpoints";
  public static final String OP_ACCOUNT_STATEMENT_SUMMARY = "Request account statement by email";
  public static final String OP_ACCOUNT_STATEMENT_DESCRIPTION =
      "Generates a PDF account statement for the given date range and sends it to the authenticated user's email address.";
  public static final String MSG_ACCOUNT_STATEMENT = "Account statement sent to your email";

  // ============= VAS BASE PATHS =============
  public static final String VAS_BASE_PATH = API_VERSION_V1 + "/vas";

  // ============= VAS ENDPOINTS =============
  public static final String VAS_BILLER_GROUPS_ENDPOINT = "/biller-groups";
  public static final String VAS_BILLERS_ENDPOINT = "/billers";
  public static final String VAS_PACKAGES_ENDPOINT = "/packages";
  public static final String VAS_CUSTOMER_LOOKUP_ENDPOINT = "/customer-lookup";
  public static final String VAS_PAY_ENDPOINT = "/pay";
  public static final String VAS_TRANSACTION_ENDPOINT = "/transaction";
  public static final String VAS_HISTORY_ENDPOINT = "/history";
  public static final String VAS_HISTORY_DETAIL_ENDPOINT = "/history/{id}";

  // ============= VAS SWAGGER TAG =============
  public static final String TAG_VAS = "VAS";
  public static final String TAG_VAS_DESCRIPTION =
      "Value Added Services — airtime, data, electricity, and betting";

  // ============= VAS SWAGGER OPERATIONS =============
  public static final String OP_VAS_BILLER_GROUPS_SUMMARY = "List biller groups";
  public static final String OP_VAS_BILLER_GROUPS_DESCRIPTION =
      "Returns all active biller categories (e.g. Airtime, Data, Electric Discos, Betting).";

  public static final String OP_VAS_BILLERS_SUMMARY = "List billers by group";
  public static final String OP_VAS_BILLERS_DESCRIPTION =
      "Returns all active billers under the specified biller group slug "
          + "(e.g. AIRTIME → MTN, Airtel, Glo, 9Mobile).";

  public static final String OP_VAS_PACKAGES_SUMMARY = "List packages by biller";
  public static final String OP_VAS_PACKAGES_DESCRIPTION =
      "Returns all active packages under the specified biller slug "
          + "(e.g. MTN → data bundles; IKEDC → Prepaid, Postpaid meter types).";

  public static final String OP_VAS_CUSTOMER_LOOKUP_SUMMARY = "Validate customer account";
  public static final String OP_VAS_CUSTOMER_LOOKUP_DESCRIPTION =
      "Validates a customer account at a biller (meter number for electricity, "
          + "user ID for betting). Returns customer name and any outstanding amount. "
          + "Required before paying for billers that support validation.";

  public static final String OP_VAS_PAY_SUMMARY = "Process VAS payment";
  public static final String OP_VAS_PAY_DESCRIPTION =
      "Vends value to the customer's account at the biller (airtime top-up, data bundle, "
          + "electricity token, or betting wallet deposit). Requires a valid pinAuthToken "
          + "obtained from the validate-pin endpoint.";

  public static final String OP_VAS_TRANSACTION_SUMMARY = "Requery VAS transaction";
  public static final String OP_VAS_TRANSACTION_DESCRIPTION =
      "Looks up the status and full details of a previously submitted VAS payment. "
          + "Pass either paymentReference or transactionId. "
          + "Use this to poll transactions with PENDING or AWAITING_SERVICE_PROVIDER status.";

  // ============= VAS RESPONSE MESSAGES =============
  public static final String MSG_VAS_BILLER_GROUPS = "Biller groups retrieved";
  public static final String MSG_VAS_BILLER_GROUPS_DESC = "Available VAS biller categories";
  public static final String MSG_VAS_BILLERS = "Billers retrieved";
  public static final String MSG_VAS_BILLERS_DESC = "Available billers for the selected category";
  public static final String MSG_VAS_PACKAGES = "Packages retrieved";
  public static final String MSG_VAS_PACKAGES_DESC = "Available packages for the selected biller";
  public static final String MSG_VAS_CUSTOMER_LOOKUP = "Customer account validated";
  public static final String MSG_VAS_CUSTOMER_LOOKUP_DESC =
      "Customer details retrieved from biller";
  public static final String MSG_VAS_PAY = "Payment processed successfully";
  public static final String MSG_VAS_PAY_DESC = "Value has been vended to the customer's account";
  public static final String MSG_VAS_TRANSACTION = "Transaction details retrieved";
  public static final String MSG_VAS_TRANSACTION_DESC = "VAS transaction details";

  public static final String OP_VAS_HISTORY_SUMMARY = "VAS transaction history";
  public static final String OP_VAS_HISTORY_DESCRIPTION =
      "Returns a paginated list of the authenticated user's VAS transactions, most recent first.";
  public static final String MSG_VAS_HISTORY = "Transaction history retrieved";
  public static final String MSG_VAS_HISTORY_DESC = "Paginated VAS transaction history";

  public static final String OP_VAS_HISTORY_DETAIL_SUMMARY = "VAS transaction receipt";
  public static final String OP_VAS_HISTORY_DETAIL_DESCRIPTION =
      "Returns the full receipt details for a single VAS transaction by its ID.";
  public static final String MSG_VAS_HISTORY_DETAIL = "Transaction details retrieved";
  public static final String MSG_VAS_HISTORY_DETAIL_DESC = "VAS transaction receipt";

  public static final String VAS_FREQUENT_ENDPOINT = "/frequent";
  public static final String OP_VAS_FREQUENT_SUMMARY = "Top frequent VAS beneficiaries";
  public static final String OP_VAS_FREQUENT_DESCRIPTION =
      "Returns the top 3 most-used recipients for a given biller group "
          + "(e.g. AIRTIME_AND_DATA, ELECTRIC_DISCO). "
          + "Only CONFIRMED transactions are counted.";
  public static final String MSG_VAS_FREQUENT = "Frequent beneficiaries retrieved";
  public static final String MSG_VAS_FREQUENT_DESC =
      "Top 3 frequent VAS recipients for the selected type";

  // ==================== USER MANAGEMENT CONTROLLER (OPERATION DOCS) ====================
  public static final String OP_UPDATE_NOTIFICATION_PREFERENCES_SUMMARY =
      "Update notification preferences";
  public static final String OP_UPDATE_NOTIFICATION_PREFERENCES_DESCRIPTION =
      "Toggle sms_alert and email_alert for the authenticated user";
  public static final String OP_GET_ACTIVE_DEVICES_SUMMARY = "List active sessions";
  public static final String OP_GET_ACTIVE_DEVICES_DESCRIPTION =
      "Returns all devices with an active session for the authenticated user. "
          + "The current device is flagged with isCurrent=true.";
  public static final String OP_GET_MANAGE_DEVICES_SUMMARY = "Manage devices";
  public static final String OP_GET_MANAGE_DEVICES_DESCRIPTION =
      "Returns the current device with its last 10 login events, plus all other devices "
          + "the user has previously logged in from. No logout action is exposed — "
          + "single-session enforcement means other devices are already inactive.";
  public static final String OP_LOGOUT_DEVICE_SUMMARY = "Logout a specific device";
  public static final String OP_LOGOUT_DEVICE_DESCRIPTION =
      "Terminates the active session for the specified device. Requires a valid pinAuthToken.";
  public static final String OP_LOGOUT_OTHER_DEVICES_SUMMARY = "Terminate all other sessions";
  public static final String OP_LOGOUT_OTHER_DEVICES_DESCRIPTION =
      "Terminates all active sessions except the one on the current device. Requires a valid pinAuthToken.";
  public static final String OP_INITIATE_CHANGE_PASSWORD_SUMMARY =
      "Step 1: Initiate change password";
  public static final String OP_INITIATE_CHANGE_PASSWORD_DESCRIPTION =
      "Sends a 6-digit OTP to the authenticated user's registered phone number to begin the "
          + "change password flow. Returns a sessionReference to be used in subsequent steps.";
  public static final String OP_VERIFY_CHANGE_PASSWORD_OTP_SUMMARY = "Step 2: Verify OTP";
  public static final String OP_VERIFY_CHANGE_PASSWORD_OTP_DESCRIPTION =
      "Validates the 6-digit OTP sent to the user's phone number. "
          + "On success, marks the session as verified so the user can proceed to set a new password.";
  public static final String OP_RESEND_CHANGE_PASSWORD_OTP_SUMMARY = "Resend change password OTP";
  public static final String OP_RESEND_CHANGE_PASSWORD_OTP_DESCRIPTION =
      "Resends the OTP to the user's registered phone number. Subject to a 30-second cooldown.";
  public static final String OP_CONFIRM_CHANGE_PASSWORD_SUMMARY = "Step 3: Set new password";
  public static final String OP_CONFIRM_CHANGE_PASSWORD_DESCRIPTION =
      "Sets the new password after OTP verification. All active sessions are terminated "
          + "and biometric credentials are revoked upon success.";
  public static final String OP_INITIATE_CHANGE_EMAIL_SUMMARY =
      "Step 1 of 3: Enter new email address";
  public static final String OP_INITIATE_CHANGE_EMAIL_DESCRIPTION =
      "Validates that the new email is not already verified by another account, then sends a "
          + "6-digit OTP to that address. Returns a sessionReference for subsequent steps.";
  public static final String OP_VERIFY_CHANGE_EMAIL_OTP_SUMMARY =
      "Step 2 of 3: Verify OTP sent to new email address";
  public static final String OP_VERIFY_CHANGE_EMAIL_OTP_DESCRIPTION =
      "Validates the 6-digit OTP sent to the new address. On success marks the session as "
          + "verified so the user can proceed to authorise the update with their PIN.";
  public static final String OP_RESEND_CHANGE_EMAIL_OTP_SUMMARY = "Resend change email OTP";
  public static final String OP_RESEND_CHANGE_EMAIL_OTP_DESCRIPTION =
      "Resends the OTP to the new email address. Subject to a 30-second cooldown.";
  public static final String OP_CONFIRM_CHANGE_EMAIL_SUMMARY =
      "Step 3 of 3: Authorise update with transaction PIN";
  public static final String OP_CONFIRM_CHANGE_EMAIL_DESCRIPTION =
      "Verifies the pinAuthToken and updates the user's email address. "
          + "Requires OTP to have been verified in Step 2.";
  public static final String OP_INITIATE_CHANGE_PHONE_SUMMARY =
      "Step 1 of 3: Enter new phone number";
  public static final String OP_INITIATE_CHANGE_PHONE_DESCRIPTION =
      "Validates that the new phone number is not already in use, then sends a 6-digit OTP "
          + "to that number. Returns a sessionReference for subsequent steps.";
  public static final String OP_VERIFY_CHANGE_PHONE_OTP_SUMMARY =
      "Step 2 of 3: Verify OTP sent to new phone number";
  public static final String OP_VERIFY_CHANGE_PHONE_OTP_DESCRIPTION =
      "Validates the 6-digit OTP sent to the new number. On success marks the session as "
          + "verified so the user can proceed to authorise the update with their PIN.";
  public static final String OP_RESEND_CHANGE_PHONE_OTP_SUMMARY = "Resend change phone OTP";
  public static final String OP_RESEND_CHANGE_PHONE_OTP_DESCRIPTION =
      "Resends the OTP to the new phone number. Subject to a 30-second cooldown.";
  public static final String OP_CONFIRM_CHANGE_PHONE_SUMMARY =
      "Step 3 of 3: Authorise update with transaction PIN";
  public static final String OP_CONFIRM_CHANGE_PHONE_DESCRIPTION =
      "Verifies the pinAuthToken and updates the user's phone number. "
          + "Requires OTP to have been verified in Step 2.";
  public static final String OP_INITIATE_FORGOT_PIN_SUMMARY =
      "Forgot PIN – Step 1 of 3: Send verification code";
  public static final String OP_INITIATE_FORGOT_PIN_DESCRIPTION =
      "Sends a 6-digit OTP automatically: to the user's verified email if emailAlert is "
          + "enabled, otherwise to their registered phone number. Returns a sessionReference.";
  public static final String OP_VERIFY_FORGOT_PIN_OTP_SUMMARY =
      "Forgot PIN – Step 2 of 3: Verify OTP";
  public static final String OP_VERIFY_FORGOT_PIN_OTP_DESCRIPTION =
      "Validates the 6-digit OTP. On success marks the session as verified.";
  public static final String OP_RESEND_FORGOT_PIN_OTP_SUMMARY = "Forgot PIN – Resend OTP";
  public static final String OP_RESEND_FORGOT_PIN_OTP_DESCRIPTION =
      "Resends the OTP to the same channel used in Step 1. Subject to a 30-second cooldown.";
  public static final String OP_CONFIRM_FORGOT_PIN_SUMMARY =
      "Forgot PIN – Step 3 of 3: Set new PIN";
  public static final String OP_CONFIRM_FORGOT_PIN_DESCRIPTION =
      "Sets the new 4-digit transaction PIN after OTP verification. "
          + "All active sessions are terminated upon success.";
  public static final String OP_VERIFY_OLD_PIN_SUMMARY = "Step 1: Verify current transaction PIN";
  public static final String OP_VERIFY_OLD_PIN_DESCRIPTION =
      "Validates the user's existing 4-digit transaction PIN. "
          + "On success returns a sessionReference to be used when setting the new PIN.";
  public static final String OP_CONFIRM_CHANGE_PIN_SUMMARY = "Step 2: Set new transaction PIN";
  public static final String OP_CONFIRM_CHANGE_PIN_DESCRIPTION =
      "Sets the new 4-digit transaction PIN after verifying the old one. "
          + "All active sessions are terminated upon success.";
  public static final String OP_CHANGE_ADDRESS_SUMMARY = "Step 1 of 2: Submit new address";
  public static final String OP_CHANGE_ADDRESS_DESCRIPTION =
      "Holds the proposed address for 30 minutes. The current address is unchanged. "
          + "Follow with the document upload to complete the request.";
  public static final String OP_CHANGE_ADDRESS_DOCUMENT_SUMMARY =
      "Step 2 of 2: Submit address document";
  public static final String OP_CHANGE_ADDRESS_DOCUMENT_DESCRIPTION =
      "Uploads the supporting document, verifies it against the address from step 1 and "
          + "sends the change request to backoffice for review.";
  public static final String MSG_CHANGE_REQUEST_PENDING =
      "You already have a pending %s change request awaiting review";
  public static final String MSG_CHANGE_ADDRESS_SUBMITTED =
      "Address change request submitted. Pending review.";
  public static final String MSG_CHANGE_ADDRESS_RECEIVED =
      "Address received. Upload a supporting document.";
}

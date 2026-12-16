package com.fundquest.digitalbanking.common.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ErrorConstants {

  // ==================== REGISTRATION ERROR CODES ====================
  public static final String PHONE_NUMBER_ALREADY_EXISTS = "ERR_REG_001";
  public static final String INVALID_OTP = "ERR_REG_002";
  public static final String BVN_ALREADY_EXISTS = "ERR_REG_003";
  public static final String BVN_VERIFICATION_FAILED = "ERR_REG_004";
  public static final String IDENTITY_NOT_CONFIRMED = "ERR_REG_005";
  public static final String NIN_ALREADY_EXISTS = "ERR_REG_006";
  public static final String NIN_VERIFICATION_FAILED = "ERR_REG_007";
  public static final String SELFIE_VERIFICATION_FAILED = "ERR_REG_008";
  public static final String INVALID_STEP_PROGRESSION = "ERR_REG_009";
  public static final String SESSION_NOT_FOUND = "ERR_REG_010";
  public static final String SESSION_EXPIRED = "ERR_REG_011";
  public static final String SESSION_ALREADY_COMPLETED = "ERR_REG_012";
  public static final String ONBOARDING_ALREADY_COMPLETE = "ERR_REG_013";
  public static final String ONBOARDING_NOT_STARTED = "ERR_REG_014";
  public static final String IDENTITY_DETAILS_REJECTED = "ERR_REG_015";
  public static final String EMAIL_ALREADY_EXISTS = "ERR_REG_016";
  public static final String EMAIL_CLAIMED_BY_ANOTHER = "ERR_REG_017";
  public static final String EMAIL_NOT_CAPTURED = "ERR_REG_018";
  public static final String ACCOUNT_ALREADY_ONBOARDED = "ERR_REG_019";
  public static final String EXISTING_CUSTOMER_DATA_NOT_FOUND = "ERR_REG_020";
  public static final String EXISTING_CUSTOMER_NOT_FOUND = "ERR_REG_021";
  public static final String EXISTING_CUSTOMER_RESEND_COOLDOWN = "ERR_REG_022";
  public static final String EXISTING_CUSTOMER_NO_PHONE = "ERR_REG_023";
  public static final String CBA_CUSTOMER_EXISTS = "ERR_REG_024";
  public static final String BACKOFFICE_ACTIVATION_UNAVAILABLE = "ERR_REG_040";
  public static final String BACKOFFICE_ONBOARDING_PENDING = "ERR_REG_041";
  public static final String MSG_BACKOFFICE_ACTIVATION_UNAVAILABLE =
      "Activation is not available for this email. Try logging in or use Forgot Password";
  public static final String MSG_BACKOFFICE_ONBOARDING_PENDING =
      "Your profile has already been created. Use the activation link emailed to you";

  // ==================== REGISTRATION ERROR MESSAGES ====================
  public static final String MSG_PHONE_NUMBER_ALREADY_EXISTS =
      "This phone number is already registered with an account";
  public static final String MSG_EMAIL_ALREADY_EXISTS =
      "This email address is already registered with another account";
  public static final String MSG_EMAIL_CLAIMED_BY_ANOTHER =
      "This email has already been verified by another account. Please use a different email address";
  public static final String MSG_EMAIL_NOT_CAPTURED =
      "No email address found for this session. Please enter your email first";
  public static final String MSG_ACCOUNT_ALREADY_ONBOARDED =
      "This account is already registered on FundQuest. Please log in instead";
  public static final String MSG_EXISTING_CUSTOMER_DATA_NOT_FOUND =
      "Session data not found or has expired. Please start the verification process again";
  public static final String MSG_EXISTING_CUSTOMER_NOT_FOUND =
      "No customer record found for the provided account number";
  public static final String MSG_EXISTING_CUSTOMER_RESEND_COOLDOWN =
      "Please wait 60 seconds before requesting another OTP";
  public static final String MSG_EXISTING_CUSTOMER_NO_PHONE =
      "No phone number is registered for this account in our records. Please visit a branch for assistance";
  public static final String MSG_CBA_CUSTOMER_EXISTS =
      "An account is already linked to this phone number. Please sign up with your account number instead";
  public static final String MSG_INVALID_OTP = "Invalid or expired OTP. Please request a new one";
  public static final String MSG_BVN_ALREADY_EXISTS =
      "This BVN is already registered with another account";
  public static final String MSG_BVN_VERIFICATION_FAILED =
      "BVN verification failed. Please check the BVN and try again";
  public static final String MSG_IDENTITY_NOT_CONFIRMED =
      "Identity verification data not found or expired. Please restart the verification process";
  public static final String MSG_IDENTITY_DETAILS_REJECTED =
      "Identity details not confirmed. Please verify your identity information again with the correct details";
  public static final String MSG_NIN_ALREADY_EXISTS =
      "This NIN is already registered with another account";
  public static final String MSG_NIN_VERIFICATION_FAILED =
      "NIN verification failed. Please check the NIN and try again";
  public static final String MSG_SELFIE_VERIFICATION_FAILED =
      "Facial verification failed. Please ensure your face is clearly visible and try again";
  public static final String MSG_INVALID_STEP_PROGRESSION =
      "Invalid registration step progression. Please follow the correct onboarding flow";
  public static final String MSG_SESSION_NOT_FOUND =
      "Registration session not found or has expired";
  public static final String MSG_SESSION_EXPIRED =
      "Your registration session has expired. Please start over";
  public static final String MSG_SESSION_ALREADY_COMPLETED =
      "This registration session has already been completed";
  public static final String MSG_ONBOARDING_ALREADY_COMPLETE =
      "Your onboarding is already complete. No action needed";
  public static final String MSG_ONBOARDING_NOT_STARTED =
      "No pending onboarding found. Please start registration from the beginning";

  // ==================== IDENTITY VERIFICATION ERROR CODES ====================
  public static final String BVN_ALREADY_VERIFIED = "ERR_IV_005";
  public static final String NIN_ALREADY_VERIFIED = "ERR_IV_006";
  public static final String IDENTITY_VERIFICATION_MISMATCH = "ERR_IV_007";
  public static final String IDENTITY_VERIFICATION_INPUT_MISSING = "ERR_IV_008";
  public static final String STATES_FETCH_FAILED = "ERR_IV_STATES";
  public static final String LGAS_FETCH_FAILED = "ERR_IV_LGAS";
  public static final String REVERSE_GEOCODE_FAILED = "ERR_IV_GEOCODE";
  public static final String ADDRESS_SUGGEST_FAILED = "ERR_IV_ADDR_SUGGEST";
  public static final String DOCUMENT_UPLOAD_FAILED = "ERR_IV_UPLOAD";
  public static final String DOCUMENT_VERIFICATION_FAILED = "ERR_IV_DOC_VERIFY";

  // ==================== IDENTITY VERIFICATION ERROR MESSAGES ====================
  public static final String MSG_BVN_ALREADY_VERIFIED = "BVN is already verified for this account";
  public static final String MSG_NIN_ALREADY_VERIFIED = "NIN is already verified for this account";
  public static final String MSG_IDENTITY_VERIFICATION_MISMATCH =
      "Identity details do not match the records on your account";
  public static final String MSG_IDENTITY_VERIFICATION_INPUT_MISSING =
      "Either BVN or NIN must be provided";
  public static final String MSG_STATES_FETCH_FAILED = "Failed to fetch states";
  public static final String MSG_LGAS_FETCH_FAILED = "Failed to fetch LGAs";
  public static final String MSG_REVERSE_GEOCODE_FAILED = "Reverse geocode failed";
  public static final String MSG_ADDRESS_SUGGEST_FAILED = "Address suggestion failed";
  public static final String MSG_DOCUMENT_UPLOAD_FAILED = "Document upload failed";
  public static final String MSG_DOCUMENT_VERIFICATION_FAILED = "Document verification failed";

  // ==================== ADDRESS VERIFICATION ERROR CODES ====================
  public static final String ADDRESS_NOT_FOUND = "ERR_ADDR_001";
  public static final String DOCUMENT_NOT_UPLOADED = "ERR_ADDR_002";
  public static final String ADDRESS_VERIFICATION_PENDING = "ERR_ADDR_003";
  public static final String CHANGE_REQUEST_PENDING = "ERR_CHGREQ_001";

  // ==================== ADDRESS VERIFICATION ERROR MESSAGES ====================
  public static final String MSG_ADDRESS_NOT_FOUND =
      "No address record found. Please submit your address details first";
  public static final String MSG_DOCUMENT_NOT_UPLOADED =
      "No document uploaded. Please upload a document before submitting";
  public static final String MSG_ADDRESS_VERIFICATION_PENDING =
      "Your address is currently under verification and cannot be changed at this time";

  // ==================== PASSWORD RECOVERY ERROR CODES ====================
  public static final String PHONE_NUMBER_NOT_FOUND = "ERR_PWD_001";
  public static final String EMAIL_NOT_FOUND = "ERR_PWD_008";
  public static final String PASSWORD_RECOVERY_SESSION_INVALID = "ERR_PWD_002";
  public static final String PASSWORD_RECOVERY_SESSION_EXPIRED = "ERR_PWD_003";
  public static final String PASSWORD_RECOVERY_OTP_INVALID = "ERR_PWD_004";
  public static final String PASSWORD_RECOVERY_OTP_NOT_VERIFIED = "ERR_PWD_005";
  public static final String PASSWORD_RECOVERY_OTP_ALREADY_VERIFIED = "ERR_PWD_006";
  public static final String PASSWORD_RECOVERY_RESEND_COOLDOWN = "ERR_PWD_007";
  public static final String PASSWORD_RECENTLY_USED = "ERR_PWD_009";

  // ==================== PASSWORD RECOVERY ERROR MESSAGES ====================
  public static final String MSG_PHONE_NUMBER_NOT_FOUND =
      "Phone number not registered. Please check and try again";
  public static final String MSG_EMAIL_NOT_FOUND =
      "Email address not registered. Please check and try again";
  public static final String MSG_PASSWORD_RECOVERY_SESSION_INVALID =
      "Invalid password recovery session";
  public static final String MSG_PASSWORD_RECOVERY_SESSION_EXPIRED =
      "Password recovery session has expired. Please start the process again";
  public static final String MSG_PASSWORD_RECOVERY_OTP_INVALID =
      "Invalid or expired OTP. Please request a new one";
  public static final String MSG_PASSWORD_RECOVERY_OTP_NOT_VERIFIED =
      "OTP must be verified before resetting password";
  public static final String MSG_PASSWORD_RECOVERY_OTP_ALREADY_VERIFIED =
      "OTP has already been verified. Please proceed to reset your password";
  public static final String MSG_PASSWORD_RECOVERY_RESEND_COOLDOWN =
      "Please wait 60 seconds before requesting another OTP";
  public static final String MSG_PASSWORD_RECENTLY_USED =
      "You cannot reuse a recently used password";

  // ==================== BIOMETRIC ERROR CODES ====================
  public static final String BIOMETRIC_DEVICE_NOT_VERIFIED = "ERR_BIO_001";
  public static final String BIOMETRIC_TOKEN_INVALID = "ERR_BIO_002";
  public static final String BIOMETRIC_TOKEN_EXPIRED = "ERR_BIO_003";
  public static final String BIOMETRIC_NOT_ENABLED = "ERR_BIO_004";
  public static final String BIOMETRIC_NOT_SUPPORTED_FOR_BROWSER = "ERR_BIO_005";

  // ==================== BIOMETRIC ERROR MESSAGES ====================
  public static final String MSG_BIOMETRIC_DEVICE_NOT_VERIFIED =
      "Biometric login can only be set up on a verified device. Please complete device verification first";
  public static final String MSG_BIOMETRIC_TOKEN_INVALID =
      "Biometric token is invalid. Please set up biometric login again";
  public static final String MSG_BIOMETRIC_TOKEN_EXPIRED =
      "Biometric login has expired. Please set up biometric login again";
  public static final String MSG_BIOMETRIC_NOT_ENABLED =
      "Biometric login is not enabled for this account";
  public static final String MSG_BIOMETRIC_NOT_SUPPORTED_FOR_BROWSER =
      "Biometric login is not supported for browser clients";

  // ==================== AUTHENTICATION ERROR CODES ====================
  public static final String UNAUTHORIZED = "ERR_AUTH_001";
  public static final String INVALID_CREDENTIALS = "ERR_AUTH_002";
  public static final String TOKEN_EXPIRED = "ERR_AUTH_003";
  public static final String TOKEN_INVALID = "ERR_AUTH_004";
  public static final String ACCESS_DENIED = "ERR_AUTH_005";
  public static final String ACCOUNT_INACTIVE = "ERR_AUTH_006";
  public static final String ACCOUNT_NOT_FOUND = "ERR_AUTH_007";
  public static final String USER_NOT_FOUND = "ERR_AUTH_008";
  public static final String INVALID_TOKEN = "ERR_AUTH_009";
  public static final String TOKEN_BLACKLISTED = "ERR_AUTH_010";
  public static final String AUTHORIZATION_TOKEN_EMPTY = "ERR_AUTH_011";
  public static final String ACCOUNT_LOCKED = "ERR_AUTH_012";
  public static final String PASSCODE_NOT_SET = "ERR_AUTH_013";
  public static final String ACCOUNT_COOLOFF = "ERR_AUTH_014";
  public static final String TRANSACTION_PIN_NOT_SET = "ERR_AUTH_015";
  public static final String INCORRECT_TRANSACTION_PIN = "ERR_AUTH_016";
  public static final String PIN_OR_BIOMETRIC_REQUIRED = "ERR_AUTH_017";
  public static final String INVALID_PIN_AUTH_TOKEN = "ERR_AUTH_018";
  public static final String TRANSACTION_PIN_LOCKED = "ERR_AUTH_019";
  public static final String USER_ALREADY_EXISTS = "USER_ALREADY_EXISTS";

  // ==================== AUTHENTICATION ERROR MESSAGES ====================
  public static final String MSG_UNAUTHORIZED = "Unauthorized access";
  public static final String MSG_INVALID_CREDENTIALS = "Invalid credentials";
  public static final String MSG_TOKEN_EXPIRED = "Your session has expired. Please login again";
  public static final String MSG_TOKEN_INVALID = "Invalid authentication token";
  public static final String MSG_ACCESS_DENIED =
      "Access denied. You do not have permission to perform this action";
  public static final String MSG_ACCOUNT_INACTIVE =
      "Your account is inactive. Please contact support";
  public static final String MSG_INCORRECT_PASSWORD = "Incorrect password";
  public static final String MSG_TRANSACTION_PIN_NOT_SET =
      "Transaction PIN has not been set up for this account";
  public static final String MSG_INCORRECT_TRANSACTION_PIN = "Incorrect transaction PIN";
  public static final String MSG_TRANSACTION_PIN_LOCKED =
      "Too many incorrect PIN attempts. Please try again in a moment";
  public static final String MSG_PIN_OR_BIOMETRIC_REQUIRED =
      "Either transactionPin or biometricToken must be provided";
  public static final String MSG_INVALID_PIN_AUTH_TOKEN =
      "Transaction authentication token is invalid or has expired. Please re-authenticate";
  public static final String MSG_INCORRECT_OTP = "Incorrect OTP";
  public static final String MSG_ACCOUNT_COOLOFF =
      "Your account has been temporarily locked for 15 minutes due to multiple failed login attempts. Please try again later";
  public static final String MSG_ACCOUNT_LOCKED =
      "Your account has been locked for 1 hour due to multiple failed login attempts. Please reset your password or contact support";
  public static final String MSG_PASSCODE_NOT_SET =
      "Passcode login is not set up for this account. Please log in with your password";
  public static final String MSG_ACCOUNT_NOT_FOUND = "Account not found for this user";
  public static final String MSG_ACCOUNT_OWNERSHIP_MISMATCH =
      "Account number does not belong to the authenticated user";
  public static final String MSG_USER_NOT_FOUND = "User not found";
  public static final String MSG_INVALID_TOKEN = "Invalid authentication token";
  public static final String MSG_TOKEN_BLACKLISTED = "This token has been revoked";
  public static final String MSG_AUTHORIZATION_TOKEN_EMPTY =
      "Authorization token is missing or invalid. Please provide a valid Bearer token";
  public static final String MSG_USER_ALREADY_EXISTS =
      "An account with these identity details already exists. Please contact support.";

  // ==================== CBA INTEGRATION ERROR CODES ====================
  public static final String CBA_CUSTOMER_CREATION_FAILED = "ERR_CBA_001";
  public static final String CUSTOMER_LINKAGE_NOT_FOUND = "ERR_CBA_002";

  // ==================== CBA INTEGRATION ERROR MESSAGES ====================
  public static final String MSG_CBA_CUSTOMER_CREATION_FAILED =
      "Failed to register customer with core banking. Please try again";
  public static final String MSG_CUSTOMER_LINKAGE_NOT_FOUND =
      "Customer is not linked to a core banking customer. Please contact support";

  // ==================== BUSINESS ERROR CODES ====================
  public static final String RESOURCE_NOT_FOUND = "ERR_BUS_001";
  public static final String DUPLICATE_RESOURCE = "ERR_BUS_002";
  public static final String INVALID_REQUEST = "ERR_BUS_003";
  public static final String BUSINESS_LOGIC_ERROR = "ERR_BUS_004";

  // ==================== BUSINESS ERROR MESSAGES ====================
  public static final String MSG_RESOURCE_NOT_FOUND = "Requested resource not found";
  public static final String MSG_DUPLICATE_RESOURCE = "Resource already exists";
  public static final String MSG_INVALID_REQUEST = "Invalid request parameters";
  public static final String MSG_BUSINESS_LOGIC_ERROR = "Business logic validation failed";

  // ==================== VALIDATION ERROR CODES ====================
  public static final String VALIDATION_ERROR = "ERR_VAL_001";
  public static final String INVALID_PHONE_NUMBER = "ERR_VAL_002";
  public static final String INVALID_PASSWORD = "ERR_VAL_003";
  public static final String INVALID_PIN = "ERR_VAL_004";

  // ==================== VALIDATION ERROR MESSAGES ====================
  public static final String MSG_VALIDATION_ERROR = "Validation failed";
  public static final String MSG_INVALID_PHONE_NUMBER = "Invalid phone number format";
  public static final String MSG_INVALID_PASSWORD = "Password does not meet requirements";
  public static final String MSG_INVALID_PIN = "Invalid PIN format";

  // ==================== SYSTEM ERROR CODES ====================
  public static final String INTERNAL_ERROR = "ERR_SYS_001";
  public static final String SERVICE_UNAVAILABLE = "ERR_SYS_002";
  public static final String DATABASE_ERROR = "ERR_SYS_003";

  // ==================== SYSTEM ERROR MESSAGES ====================
  public static final String MSG_INTERNAL_ERROR = "An internal error occurred";
  public static final String MSG_SERVICE_UNAVAILABLE = "Service temporarily unavailable";
  public static final String MSG_DATABASE_ERROR = "Database operation failed";

  // ==================== TIER UPGRADE ERROR CODES ====================
  public static final String TIER3_REQUIRES_TIER2 = "ERR_TIER_001";
  public static final String INVALID_CONSENT_TYPE = "ERR_TIER_002";

  // ==================== TIER UPGRADE ERROR MESSAGES ====================
  public static final String MSG_INVALID_CONSENT_TYPE =
      "Either bvnConsent or ninConsent must be set to true";
  public static final String MSG_TIER3_REQUIRES_TIER2 =
      "Tier 3 upgrade requires Tier 2 approval. Please complete your Tier 2 verification first";

  // ==================== TIER 3 IDENTITY ERROR CODES ====================
  public static final String TIER3_DOCUMENT_NOT_UPLOADED = "ERR_T3_001";
  public static final String TIER3_DOCUMENT_INVALID = "ERR_T3_002";
  public static final String TIER3_IDENTITY_NAME_MISMATCH = "ERR_T3_003";
  public static final String TIER3_IDENTITY_NOT_COMPLETED = "ERR_T3_004";
  public static final String TIER3_UPGRADE_PENDING = "ERR_T3_005";

  // ==================== TIER 3 IDENTITY ERROR MESSAGES ====================
  public static final String MSG_TIER3_DOCUMENT_NOT_UPLOADED =
      "No identity document uploaded. Please upload your document before submitting";
  public static final String MSG_TIER3_DOCUMENT_INVALID =
      "The identity document could not be verified. Please upload a valid, clear image of your document";
  public static final String MSG_TIER3_IDENTITY_NAME_MISMATCH =
      "The name on the document does not match the name on your account";
  public static final String MSG_TIER3_IDENTITY_NOT_COMPLETED =
      "Please complete the identity verification step before submitting next of kin details";
  public static final String MSG_TIER3_UPGRADE_PENDING =
      "A Tier 3 upgrade request is already pending review";

  // ==================== BENEFICIARY ERROR CODES ====================
  public static final String DUPLICATE_BENEFICIARY = "ERR_BEN_001";
  public static final String BENEFICIARY_NOT_FOUND = "ERR_BEN_002";

  // ==================== BENEFICIARY ERROR MESSAGES ====================
  public static final String MSG_DUPLICATE_BENEFICIARY =
      "This account number has already been added as a beneficiary for this bank";
  public static final String MSG_BENEFICIARY_NOT_FOUND = "Beneficiary not found";

  // ==================== RATE LIMIT ERROR CODES ====================
  public static final String RATE_LIMIT_EXCEEDED = "ERR_RATE_001";
  public static final String BLACKLISTED = "ERR_RATE_002";
  public static final String OTP_RESEND_LIMIT_REACHED = "ERR_RATE_003";

  // ==================== RATE LIMIT ERROR MESSAGES ====================
  public static final String MSG_RATE_LIMIT_EXCEEDED = "Too many requests. Please try again later";
  public static final String MSG_BLACKLISTED =
      "Your access has been temporarily blocked due to suspicious activity";
  public static final String MSG_OTP_RESEND_LIMIT_REACHED =
      "Maximum OTP requests reached. Please start a new session or try again later.";

  // In ErrorConstants.java
  public static final String ADDRESS_DOCUMENT_EXPIRED = "ERR_ADDR_001";
  public static final String ADDRESS_DOCUMENT_VERIFICATION_FAILED = "ERR_ADDR_002";
  public static final String ADDRESS_MISMATCH = "ERR_ADDR_003";

  // Messages
  public static final String MSG_ADDRESS_DOCUMENT_NOT_RECENT =
      "The uploaded utility bill is not recent. Please upload a recent bill.";
  public static final String MSG_ADDRESS_DOCUMENT_ANALYSIS_FAILED =
      "Document analysis was not successful. Please upload a clearer document.";
  public static final String MSG_ADDRESS_MISMATCH =
      "The address on the document does not match the submitted address.";

  // Location
  public static final String LOCATION_CONSENT_NOT_GRANTED = "ERR_LOC_001";
  public static final String MSG_LOCATION_CONSENT_NOT_GRANTED =
      "Location consent has not been granted. Please enable location access to use this feature.";

  // ==================== INVESTMENT ERROR CODES ====================
  public static final String INVESTMENT_TOKEN_INVALID = "ERR_INV_001";
  public static final String INVESTMENT_NOT_FOUND = "ERR_INV_002";
  public static final String INVESTMENT_PRODUCT_UNAVAILABLE = "ERR_INV_003";
  public static final String INVESTMENT_NOT_ACTIVE = "ERR_INV_004";
  public static final String INVESTMENT_ALREADY_MATURED = "ERR_INV_005";
  public static final String INVESTMENT_LIQUIDATION_EXCEEDS_PRINCIPAL = "ERR_INV_006";
  public static final String INVESTMENT_MINIMUM_BALANCE_VIOLATION = "ERR_INV_007";
  public static final String INVESTMENT_TENOR_TOO_LOW = "ERR_INV_008";
  public static final String INVESTMENT_PAYMENT_FREQUENCY_REQUIRED = "ERR_INV_009";
  public static final String INVESTMENT_LIQUIDATION_EXCEEDS_WITHDRAWABLE = "ERR_INV_010";
  public static final String INVESTMENT_REQUIRES_TIER3 = "ERR_INV_011";
  public static final String INVESTMENT_CREATION_FAILED = "ERR_INV_012";
  public static final String INVESTMENT_PARTIAL_LIQUIDATION_PENDING = "ERR_INV_013";
  public static final String INVESTMENT_FULL_LIQUIDATION_PENDING = "ERR_INV_015";
  public static final String INVESTMENT_INSUFFICIENT_FUNDS = "ERR_INV_014";
  public static final String MSG_INVESTMENT_PARTIAL_LIQUIDATION_PENDING =
      "A partial liquidation request for this investment is already pending approval";
  public static final String MSG_INVESTMENT_FULL_LIQUIDATION_PENDING =
      "A full liquidation request for this investment is already pending approval";
  public static final String MSG_INVESTMENT_CREATION_FAILED =
      "We could not confirm your investment. Kindly check your investments before trying again";

  // ==================== GOALVEST ACCOUNT ERROR CODES ====================
  public static final String GOALVEST_ALREADY_EXISTS = "ERR_ACC_001";
  public static final String GOALVEST_PROTECTION_DATES_REQUIRED = "ERR_ACC_002";
  public static final String GOALVEST_PROTECTION_DATES_INVALID = "ERR_ACC_003";
  public static final String GOALVEST_NOT_FOUND = "ERR_ACC_004";
  public static final String GOALVEST_CLOSURE_PENDING = "ERR_ACC_005";
  public static final String GOALVEST_PROTECTION_PENDING = "ERR_ACC_006";
  public static final String QUESTPAY_ALREADY_EXISTS = "ERR_ACC_007";
  public static final String QUESTPAY_NOT_FOUND = "ERR_ACC_008";
  public static final String QUESTPAY_CLOSURE_PENDING = "ERR_ACC_009";
  public static final String GOALVEST_HAS_ACTIVE_INVESTMENTS = "ERR_ACC_010";
  public static final String GOALVEST_INVESTMENTS_UNVERIFIED = "ERR_ACC_011";
  public static final String GOALVEST_CLOSURE_BLOCKS_INVESTMENT = "ERR_ACC_012";
  public static final String MSG_GOALVEST_CLOSURE_BLOCKS_INVESTMENT =
      "You cannot invest on your GoalVest account while its closure request is pending";
  public static final String MSG_GOALVEST_HAS_ACTIVE_INVESTMENTS =
      "Kindly close all active investments before closing your GoalVest account";
  public static final String MSG_GOALVEST_INVESTMENTS_UNVERIFIED =
      "We could not confirm your investments right now. Kindly try again later";
  public static final String MSG_QUESTPAY_ALREADY_EXISTS = "You already have a QuestPay account";
  public static final String MSG_QUESTPAY_NOT_FOUND = "No active QuestPay account found";
  public static final String MSG_QUESTPAY_CLOSURE_PENDING =
      "A closure request for your QuestPay account is already pending";
  public static final String MSG_GOALVEST_PROTECTION_PENDING =
      "An account protection update for your GoalVest account is already pending";
  public static final String MSG_GOALVEST_NOT_FOUND = "No active GoalVest account found";
  public static final String MSG_GOALVEST_CLOSURE_PENDING =
      "A closure request for your GoalVest account is already pending";
  public static final String GOALVEST_ACCOUNT_REQUIRED = "ERR_ACC_004";
  public static final String ACCOUNT_PROFILE_SOURCE_FAILURE = "ERR_ACC_005";
  public static final String MSG_PROFILE_ACCOUNTS_UNAVAILABLE =
      "Unable to load profile accounts from the account service";
  public static final String MSG_GOALVEST_ACCOUNT_REQUIRED =
      "A GoalVest account is required to create a Goalvest Note";
  public static final String MSG_GOALVEST_ALREADY_EXISTS = "You already have a GoalVest account";
  public static final String MSG_GOALVEST_PROTECTION_DATES_REQUIRED =
      "Start and end dates are required when account protection is enabled";
  public static final String MSG_GOALVEST_PROTECTION_DATES_INVALID =
      "Protection start date cannot be in the past and end date must be after the start date";

  // ==================== REFRESH TOKEN ERROR CODES ====================
  public static final String INVALID_REFRESH_TOKEN = "ERR_AUTH_011";
  public static final String MSG_INVALID_REFRESH_TOKEN =
      "Invalid or expired refresh token. Please login again";

  // ==================== INVESTMENT ERROR MESSAGES ====================
  public static final String MSG_INVESTMENT_TOKEN_INVALID =
      "Invalid or tampered reference token. Please request a new preview and try again";
  public static final String MSG_INVESTMENT_NOT_FOUND = "Investment record not found";
  public static final String MSG_INVESTMENT_PRODUCT_UNAVAILABLE =
      "No active investment product is available at this time";
  public static final String MSG_INVESTMENT_NOT_ACTIVE =
      "Top-up is only allowed for active investments";
  public static final String MSG_INVESTMENT_ALREADY_MATURED =
      "Investment has already matured and cannot be topped up";
  public static final String MSG_INVESTMENT_LIQUIDATION_EXCEEDS_PRINCIPAL =
      "Liquidation amount cannot exceed current principal";
  public static final String MSG_INVESTMENT_MINIMUM_BALANCE_VIOLATION =
      "Remaining balance after partial liquidation would fall below the minimum investment amount";
  public static final String MSG_INVESTMENT_REQUIRES_TIER3 =
      "Investments are only available to Tier 3 accounts. Please upgrade your account to continue";
  public static final String MSG_INVESTMENT_TENOR_TOO_LOW =
      "Tenor days must be greater than the current remaining tenor of %d days";
  public static final String MSG_INVESTMENT_PAYMENT_FREQUENCY_REQUIRED =
      "Payment frequency is required for Stable Fund investments";
  public static final String MSG_INVESTMENT_LIQUIDATION_EXCEEDS_WITHDRAWABLE =
      "Withdrawal amount exceeds your available accrued interest balance";
  // ==================== VAS ERROR CODES ====================
  public static final String VAS_PROVIDER_ERROR = "ERR_VAS_001";
  public static final String VAS_CUSTOMER_NOT_FOUND = "ERR_VAS_002";
  public static final String VAS_VEND_FAILED = "ERR_VAS_003";
  public static final String VAS_TRANSACTION_NOT_FOUND = "ERR_VAS_004";
  public static final String VAS_DEBIT_FAILED = "ERR_VAS_005";

  // ==================== VAS ERROR MESSAGES ====================
  public static final String MSG_VAS_PROVIDER_ERROR =
      "VAS provider is temporarily unavailable. Please try again";
  public static final String MSG_VAS_CUSTOMER_NOT_FOUND =
      "Customer account not found on the selected biller";
  public static final String MSG_VAS_VEND_FAILED =
      "Value vending failed. Please check your details and try again";
  public static final String MSG_VAS_TRANSACTION_NOT_FOUND = "VAS transaction not found";
  public static final String MSG_VAS_DEBIT_FAILED =
      "Unable to debit your account for this payment. Please try again";
  public static final String MSG_VAS_IDEMPOTENCY_KEY_BLANK =
      "Idempotency-Key header must not be blank";

  public static final String MSG_INSTANT_PAY_NOT_SUPPORTED = "INSTANT_PAY is not yet supported";
  public static final String MSG_INSTANT_PAY_PRODUCT_UNAVAILABLE =
      "No active InstantValueNote product available for a %d-day tenor. "
          + "Supported tenors are 90 to 365 days with a minimum of ₦500,000";
  public static final String MSG_GOAL_VEST_PRODUCT_UNAVAILABLE =
      "GoalVest is not available for a %d-day tenor";

  public static final String MSG_STABLE_FUND_PRODUCT_UNAVAILABLE =
      "No active Stable Fund product available for a %d-day tenor with the specified amount. "
          + "Supported tenors are 90 to 365 days with a minimum of ₦500,000";
  public static final String MSG_QUEST_SAVE_PRODUCT_UNAVAILABLE =
      "No active product available for a %d-day tenor with the specified amount. "
          + "Supported tenors are 30, 60, 90, 180, or 365 days with a minimum of ₦50,000";
  public static final String MSG_QUEST_LOCK_PRODUCT_UNAVAILABLE =
      "No active QuestVault product available for a %d-day tenor. "
          + "Supported tenors are 180, 270, or 365 days with a minimum of ₦50,000";

  // ==================== CHANGE PASSWORD ERROR CODES ====================
  public static final String CHANGE_PWD_SESSION_EXPIRED = "ERR_CHG_001";
  public static final String CHANGE_PWD_OTP_INVALID = "ERR_CHG_002";
  public static final String CHANGE_PWD_OTP_NOT_VERIFIED = "ERR_CHG_003";
  public static final String CHANGE_PWD_RESEND_COOLDOWN = "ERR_CHG_004";
  public static final String CHANGE_PWD_PASSWORDS_DO_NOT_MATCH = "ERR_CHG_005";
  public static final String MSG_CHANGE_PWD_SESSION_EXPIRED =
      "Session has expired. Please initiate the change password flow again.";
  public static final String MSG_CHANGE_PWD_OTP_INVALID = "Invalid or expired verification code";
  public static final String MSG_CHANGE_PWD_OTP_NOT_VERIFIED =
      "Phone number not verified. Please verify your OTP first.";
  public static final String MSG_CHANGE_PWD_RESEND_COOLDOWN =
      "Please wait before requesting a new code";
  public static final String MSG_CHANGE_PWD_PASSWORDS_DO_NOT_MATCH =
      "New password and confirm password do not match";

  // ==================== CHANGE PIN ERROR CODES ====================
  public static final String CHANGE_PIN_INCORRECT_OLD_PIN = "ERR_PIN_001";
  public static final String CHANGE_PIN_NOT_SET = "ERR_PIN_002";
  public static final String CHANGE_PIN_SESSION_EXPIRED = "ERR_PIN_003";
  public static final String CHANGE_PIN_PINS_DO_NOT_MATCH = "ERR_PIN_004";

  public static final String MSG_CHANGE_PIN_INCORRECT_OLD_PIN = "Incorrect transaction PIN";
  public static final String MSG_CHANGE_PIN_NOT_SET =
      "No transaction PIN has been set up for this account";
  public static final String MSG_CHANGE_PIN_SESSION_EXPIRED =
      "Session has expired. Please verify your current PIN again.";
  public static final String MSG_CHANGE_PIN_PINS_DO_NOT_MATCH =
      "New PIN and confirm PIN do not match";

  // ==================== FORGOT PIN ERROR CODES ====================
  public static final String FORGOT_PIN_SESSION_EXPIRED = "ERR_FPIN_001";
  public static final String FORGOT_PIN_OTP_INVALID = "ERR_FPIN_002";
  public static final String FORGOT_PIN_OTP_NOT_VERIFIED = "ERR_FPIN_003";
  public static final String FORGOT_PIN_RESEND_COOLDOWN = "ERR_FPIN_004";
  public static final String FORGOT_PIN_PINS_DO_NOT_MATCH = "ERR_FPIN_005";
  public static final String FORGOT_PIN_NO_CONTACT = "ERR_FPIN_006";

  public static final String MSG_FORGOT_PIN_SESSION_EXPIRED =
      "Session has expired. Please initiate the PIN reset again.";
  public static final String MSG_FORGOT_PIN_OTP_INVALID = "Invalid or expired verification code";
  public static final String MSG_FORGOT_PIN_OTP_NOT_VERIFIED =
      "OTP not verified. Please verify your code first.";
  public static final String MSG_FORGOT_PIN_RESEND_COOLDOWN =
      "Please wait before requesting a new code";
  public static final String MSG_FORGOT_PIN_PINS_DO_NOT_MATCH =
      "New PIN and confirm PIN do not match";
  public static final String MSG_FORGOT_PIN_NO_CONTACT =
      "No verified contact found for the selected channel";

  // ==================== CHANGE EMAIL ERROR CODES ====================
  public static final String CHANGE_EMAIL_SESSION_EXPIRED = "ERR_EMCHG_001";
  public static final String CHANGE_EMAIL_OTP_INVALID = "ERR_EMCHG_002";
  public static final String CHANGE_EMAIL_OTP_NOT_VERIFIED = "ERR_EMCHG_003";
  public static final String CHANGE_EMAIL_RESEND_COOLDOWN = "ERR_EMCHG_004";
  public static final String CHANGE_EMAIL_ALREADY_TAKEN = "ERR_EMCHG_005";

  public static final String MSG_CHANGE_EMAIL_SESSION_EXPIRED =
      "Session has expired. Please initiate the email address change again.";
  public static final String MSG_CHANGE_EMAIL_OTP_INVALID = "Invalid or expired verification code";
  public static final String MSG_CHANGE_EMAIL_OTP_NOT_VERIFIED =
      "Email address not verified. Please verify your OTP first.";
  public static final String MSG_CHANGE_EMAIL_RESEND_COOLDOWN =
      "Please wait before requesting a new code";
  public static final String MSG_CHANGE_EMAIL_ALREADY_TAKEN =
      "This email address is already linked to another account";

  // ==================== CHANGE PHONE ERROR CODES ====================
  public static final String CHANGE_PHONE_SESSION_EXPIRED = "ERR_PHCHG_001";
  public static final String CHANGE_PHONE_OTP_INVALID = "ERR_PHCHG_002";
  public static final String CHANGE_PHONE_OTP_NOT_VERIFIED = "ERR_PHCHG_003";
  public static final String CHANGE_PHONE_RESEND_COOLDOWN = "ERR_PHCHG_004";
  public static final String CHANGE_PHONE_NUMBER_TAKEN = "ERR_PHCHG_005";

  public static final String MSG_CHANGE_PHONE_SESSION_EXPIRED =
      "Session has expired. Please initiate the phone number change again.";
  public static final String MSG_CHANGE_PHONE_OTP_INVALID = "Invalid or expired verification code";
  public static final String MSG_CHANGE_PHONE_OTP_NOT_VERIFIED =
      "Phone number not verified. Please verify your OTP first.";
  public static final String MSG_CHANGE_PHONE_RESEND_COOLDOWN =
      "Please wait before requesting a new code";
  public static final String MSG_CHANGE_PHONE_NUMBER_TAKEN =
      "This phone number is already linked to another account";

  // ==================== DEVICE SESSION ERROR CODES ====================
  public static final String MAX_SESSIONS_EXCEEDED = "ERR_DEV_001";
  public static final String DEVICE_NOT_FOUND = "ERR_DEV_002";

  public static final String MSG_MAX_SESSIONS_EXCEEDED =
      "You have reached the maximum number of active sessions (4). "
          + "Please log out of another device before logging in here.";
  public static final String MSG_DEVICE_NOT_FOUND = "Device not found";
  public static final String MSG_DEVICES_RETRIEVED = "Active sessions retrieved successfully";
  public static final String MSG_MANAGE_DEVICES_RETRIEVED = "Devices retrieved successfully";
  public static final String MSG_DEVICE_LOGGED_OUT = "Device logged out successfully";
  public static final String MSG_OTHER_SESSIONS_TERMINATED =
      "All other sessions have been terminated";
}

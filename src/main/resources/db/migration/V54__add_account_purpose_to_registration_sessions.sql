ALTER TABLE registration_sessions ADD COLUMN IF NOT EXISTS account_purpose VARCHAR(20);
ALTER TABLE registration_sessions ADD COLUMN IF NOT EXISTS account_purpose_other VARCHAR(255);

ALTER TABLE registration_sessions ADD CONSTRAINT chk_account_purpose CHECK (
    account_purpose IS NULL OR account_purpose IN
        ('GOAL_VEST', 'INVESTMENTS', 'LOAN', 'BILL_PAYMENT', 'OTHER'));

-- New onboarding step between OTP verification and password setup.
ALTER TABLE registration_sessions DROP CONSTRAINT IF EXISTS chk_step;
ALTER TABLE registration_sessions ADD CONSTRAINT chk_step CHECK (current_step IN (
    'PHONE_NUMBER_ENTRY',
    'OTP_VERIFICATION',
    'ACCOUNT_PURPOSE',
    'PASSWORD_SETUP',
    'EMAIL_CAPTURE',
    'EMAIL_OTP_VERIFICATION',
    'IDENTITY_VERIFICATION',
    'IDENTITY_CONFIRMATION',
    'SELFIE_VERIFICATION',
    'TRANSACTION_PIN_SETUP',
    'ACCOUNT_CREATION',
    'COMPLETED',
    'EXISTING_CUSTOMER_OTP_VERIFICATION',
    'EXISTING_CUSTOMER_PASSWORD_SETUP',
    'EXISTING_CUSTOMER_TRANSACTION_PIN_SETUP'));

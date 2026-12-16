ALTER TABLE user_tier3_identity
    ADD COLUMN tier3_upgrade_status VARCHAR(30);

UPDATE user_tier3_identity
SET tier3_upgrade_status = 'PENDING_VERIFICATION'
WHERE upgrade_pending = TRUE
  AND deleted = FALSE;

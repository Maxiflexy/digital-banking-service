ALTER TABLE fixed_deposit_investment
    ADD COLUMN principal_amount NUMERIC(19, 4);

-- Backfill from the latest recorded top-up / partial withdrawal where one exists.
UPDATE fixed_deposit_investment i
SET principal_amount = latest.principal_after
FROM (
    SELECT DISTINCT ON (investment_id) investment_id, principal_after
    FROM (
        SELECT investment_id, principal_after, created_at FROM investment_top_up
        UNION ALL
        SELECT investment_id, principal_after, created_at FROM investment_partial_withdrawal
    ) events
    WHERE principal_after IS NOT NULL
    ORDER BY investment_id, created_at DESC
) latest
WHERE i.id = latest.investment_id;

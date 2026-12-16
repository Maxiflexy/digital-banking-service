CREATE TABLE fixed_deposit_product_config (
    id                   VARCHAR(26)             PRIMARY KEY,
    version              TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at           TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at           TIMESTAMP WITH TIME ZONE,
    deleted              BOOLEAN                 NOT NULL DEFAULT FALSE,
    created_by           VARCHAR(255),
    updated_by           VARCHAR(255),

    mm_deal_id           VARCHAR(50)             NOT NULL,
    product_name         VARCHAR(100)            NOT NULL,
    pccode               VARCHAR(50)             NOT NULL,
    interest_rate        DECIMAL(7, 4)           NOT NULL,
    withholding_tax_rate DECIMAL(7, 4)           NOT NULL DEFAULT 10.0000,
    min_amount           DECIMAL(19, 4)          NOT NULL,
    max_amount           DECIMAL(19, 4),
    min_tenor_days       INT                     NOT NULL,
    max_tenor_days       INT                     NOT NULL,
    is_active            BOOLEAN                 NOT NULL DEFAULT TRUE
);

INSERT INTO fixed_deposit_product_config (
    id, version, created_at, deleted, created_by,
    mm_deal_id, product_name, pccode,
    interest_rate, withholding_tax_rate,
    min_amount, max_amount,
    min_tenor_days, max_tenor_days, is_active
) VALUES
(
    '01JVKPQDCFG000000000000001', NOW(), NOW(), FALSE, 'system',
    '11', 'QuestVault', '11',
    15.0000, 10.0000,
    50000.0000, NULL,
    180, 180, TRUE
),
(
    '01JVKPQDCFG000000000000002', NOW(), NOW(), FALSE, 'system',
    '11', 'QuestVault', '11',
    17.0000, 10.0000,
    50000.0000, NULL,
    270, 270, TRUE
),
(
    '01JVKPQDCFG000000000000003', NOW(), NOW(), FALSE, 'system',
    '11', 'QuestVault', '11',
    20.0000, 10.0000,
    50000.0000, NULL,
    365, 365, TRUE
);

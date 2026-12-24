-- Partner codes, prices, payment methods and payments. Amounts are whole units of the currency.
-- Phone numbers and one-time codes go straight to the provider: no column can hold them.

CREATE TABLE partners (
    partner_id    TEXT PRIMARY KEY,
    label         TEXT NOT NULL,
    created_at_ms INTEGER NOT NULL
);

CREATE TABLE partner_codes (
    code             TEXT PRIMARY KEY CHECK (code = upper(code)),
    partner_id       TEXT NOT NULL REFERENCES partners(partner_id),
    discount_percent INTEGER NOT NULL CHECK (discount_percent BETWEEN 1 AND 90),
    active           INTEGER NOT NULL DEFAULT 1,
    valid_until_ms   INTEGER
);

-- One line per merchant, for good. The discount is copied: a later change of the code does not alter it.
CREATE TABLE merchant_partners (
    user_id          TEXT PRIMARY KEY REFERENCES installations(user_id),
    partner_id       TEXT NOT NULL REFERENCES partners(partner_id),
    code             TEXT NOT NULL,
    discount_percent INTEGER NOT NULL,
    origin           TEXT NOT NULL CHECK (origin IN ('entered', 'same_phone')),
    recorded_at_ms   INTEGER NOT NULL
);
CREATE INDEX idx_merchant_partners_partner ON merchant_partners(partner_id);

CREATE TABLE partner_corrections (
    correction_id   TEXT PRIMARY KEY,
    user_id         TEXT NOT NULL REFERENCES installations(user_id),
    old_code        TEXT NOT NULL,
    new_code        TEXT NOT NULL,
    reason          TEXT NOT NULL,
    operator        TEXT NOT NULL,
    corrected_at_ms INTEGER NOT NULL
);

-- The database itself refuses a silent replacement: a correction must be written in the log first.
CREATE TRIGGER merchant_partner_needs_correction BEFORE UPDATE ON merchant_partners
WHEN NEW.user_id <> OLD.user_id OR NOT EXISTS (
    SELECT 1 FROM partner_corrections c WHERE c.user_id = OLD.user_id AND c.old_code = OLD.code
      AND c.new_code = NEW.code AND c.corrected_at_ms = NEW.recorded_at_ms)
BEGIN SELECT RAISE(ABORT, 'partner_link_is_permanent'); END;

CREATE TRIGGER merchant_partner_is_kept BEFORE DELETE ON merchant_partners
BEGIN SELECT RAISE(ABORT, 'partner_link_is_permanent'); END;

CREATE TABLE partner_code_failures (
    user_id      TEXT NOT NULL REFERENCES installations(user_id),
    failed_at_ms INTEGER NOT NULL
);
CREATE INDEX idx_code_failures ON partner_code_failures(user_id, failed_at_ms);

CREATE TABLE pass_prices (
    country        TEXT NOT NULL,
    kind           TEXT NOT NULL CHECK (kind IN ('express', 'pro')),
    currency       TEXT NOT NULL,              -- code for the provider
    currency_label TEXT NOT NULL,              -- name shown to the merchant: FCFA, Naira, Cedi...
    amount         INTEGER NOT NULL CHECK (amount > 0),
    PRIMARY KEY (country, kind)
);

-- Which provider serves which country. Changing a line changes the app without an update.
CREATE TABLE payment_routes (
    country  TEXT NOT NULL,
    provider TEXT NOT NULL,
    position INTEGER NOT NULL DEFAULT 0,
    active   INTEGER NOT NULL DEFAULT 1,
    PRIMARY KEY (country, provider)
);

CREATE TABLE checkouts (
    checkout_id   TEXT PRIMARY KEY,
    user_id       TEXT NOT NULL REFERENCES installations(user_id),
    country       TEXT NOT NULL,
    kind          TEXT NOT NULL CHECK (kind IN ('express', 'pro')),
    code_skipped  INTEGER NOT NULL DEFAULT 0,
    created_at_ms INTEGER NOT NULL
);

CREATE TABLE payments (
    payment_id         TEXT PRIMARY KEY,       -- our reference at the provider
    user_id            TEXT NOT NULL REFERENCES installations(user_id),
    checkout_id        TEXT NOT NULL REFERENCES checkouts(checkout_id),
    attempt_id         TEXT NOT NULL,
    provider           TEXT NOT NULL,
    method_code        TEXT NOT NULL,
    country            TEXT NOT NULL,
    kind               TEXT NOT NULL CHECK (kind IN ('express', 'pro')),
    currency           TEXT NOT NULL,
    full_amount        INTEGER NOT NULL,
    discount_amount    INTEGER NOT NULL CHECK (discount_amount >= 0),
    amount_due         INTEGER NOT NULL CHECK (amount_due > 0 AND amount_due = full_amount - discount_amount),
    partner_id         TEXT REFERENCES partners(partner_id),
    state              TEXT NOT NULL DEFAULT 'created'
        CHECK (state IN ('created', 'pending', 'timed_out', 'failed', 'needs_review', 'confirmed')),
    reason             TEXT,
    provider_reference TEXT,
    created_at_ms      INTEGER NOT NULL,
    checked_at_ms      INTEGER NOT NULL DEFAULT 0,
    confirmed_at_ms    INTEGER,
    UNIQUE (user_id, attempt_id),
    UNIQUE (provider, provider_reference)
);
-- A second tap cannot open a second payment while the first is still running.
CREATE UNIQUE INDEX idx_one_open_payment ON payments(user_id) WHERE state IN ('created', 'pending');
CREATE INDEX idx_payments_checkout ON payments(checkout_id, created_at_ms);
CREATE INDEX idx_payments_waiting ON payments(state, checked_at_ms);

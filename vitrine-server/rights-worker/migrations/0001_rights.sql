-- Commercial rights of VITRINE VIDÉO. No name, phone number, email or hardware identifier.
-- There is no balance column on purpose: what is left is always computed as
-- granted - consumed - reserved, so no request can debit a counter twice.

CREATE TABLE installations (
    installation_id TEXT PRIMARY KEY,
    user_id         TEXT NOT NULL UNIQUE,
    local_user_id   TEXT NOT NULL,
    token_hash      TEXT NOT NULL UNIQUE,      -- SHA-256 of the secret kept by the phone, never the secret
    -- Hash of the identifier Android gives to this app on this phone. It survives a reinstall and serves only to
    -- avoid giving the free offers twice. It never gives back credits or Passes. NULL when Android has none.
    device_mark     TEXT,
    app_version     TEXT NOT NULL,
    status          TEXT NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'blocked')),
    created_at_ms   INTEGER NOT NULL
);
CREATE INDEX idx_installations_mark ON installations(device_mark);
CREATE INDEX idx_installations_local_user ON installations(local_user_id);

CREATE TABLE credit_grants (
    grant_id      TEXT PRIMARY KEY,
    user_id       TEXT NOT NULL REFERENCES installations(user_id),
    credits       INTEGER NOT NULL CHECK (credits > 0),
    reason        TEXT NOT NULL,
    reference     TEXT NOT NULL,               -- phone mark for the welcome offer: the same one never grants twice
    created_at_ms INTEGER NOT NULL,
    UNIQUE (reason, reference)
);
CREATE INDEX idx_grants_user ON credit_grants(user_id);

CREATE TABLE passes (
    pass_id           TEXT PRIMARY KEY,
    user_id           TEXT NOT NULL REFERENCES installations(user_id),
    kind              TEXT NOT NULL CHECK (kind IN ('express', 'pro')),
    videos_limit      INTEGER,                 -- NULL: no limit
    starts_at_ms      INTEGER NOT NULL,
    expires_at_ms     INTEGER NOT NULL,
    payment_reference TEXT NOT NULL UNIQUE
);
CREATE INDEX idx_passes_user ON passes(user_id, expires_at_ms);

-- One tap on Save or Share. A reservation past expires_at_ms no longer counts:
-- the credit is free again at that instant, without any scheduled job.
CREATE TABLE operations (
    transaction_id TEXT PRIMARY KEY,
    user_id        TEXT NOT NULL REFERENCES installations(user_id),
    operation_id   TEXT NOT NULL,
    video_id       TEXT NOT NULL,
    output         TEXT NOT NULL CHECK (output IN ('save', 'share')),
    source         TEXT NOT NULL CHECK (source IN ('free', 'credit', 'express', 'pro')),
    pass_id        TEXT REFERENCES passes(pass_id),
    state          TEXT NOT NULL DEFAULT 'reserved' CHECK (state IN ('reserved', 'completed', 'cancelled')),
    charge_result  TEXT CHECK (charge_result IN ('charged', 'already_paid', 'late_not_charged')),
    reserved_at_ms INTEGER NOT NULL,
    expires_at_ms  INTEGER NOT NULL,
    settled_at_ms  INTEGER,
    UNIQUE (user_id, operation_id)
);
CREATE INDEX idx_operations_held ON operations(user_id, state, expires_at_ms);

-- Final consumption. The primary key makes a second charge of one video impossible.
CREATE TABLE charges (
    user_id        TEXT NOT NULL REFERENCES installations(user_id),
    video_id       TEXT NOT NULL,
    transaction_id TEXT NOT NULL UNIQUE REFERENCES operations(transaction_id),
    source         TEXT NOT NULL CHECK (source IN ('credit', 'express', 'pro')),
    pass_id        TEXT,
    charged_at_ms  INTEGER NOT NULL,
    PRIMARY KEY (user_id, video_id)
);
CREATE INDEX idx_charges_pass ON charges(pass_id);

CREATE TABLE events (
    event_id       TEXT PRIMARY KEY,
    user_id        TEXT NOT NULL REFERENCES installations(user_id),
    receipt_id     TEXT NOT NULL UNIQUE,
    content_hash   TEXT NOT NULL,
    event_type     TEXT NOT NULL,
    occurred_at_ms INTEGER NOT NULL,
    received_at_ms INTEGER NOT NULL,
    content        TEXT NOT NULL
);
CREATE INDEX idx_events_user ON events(user_id, received_at_ms);

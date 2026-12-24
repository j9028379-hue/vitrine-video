-- Customer support shown by the app. The newest line is the one in use; older lines stay as history.
-- EMPTY ON PURPOSE: no number or link is chosen yet.
-- Change of number, from the Cloudflare console:
--   INSERT INTO support_settings (kind, target) VALUES ('whatsapp', '<country code and number, digits only>');
-- Close the support:
--   INSERT INTO support_settings (kind) VALUES ('off');
CREATE TABLE support_settings (
    revision      INTEGER PRIMARY KEY AUTOINCREMENT,
    kind          TEXT NOT NULL CHECK (kind IN ('whatsapp', 'link', 'phone', 'email', 'off')),
    target        TEXT NOT NULL DEFAULT '',
    first_message TEXT CHECK (first_message IS NULL OR (kind = 'whatsapp' AND length(first_message) BETWEEN 1 AND 300)),
    promise_fr    TEXT CHECK (length(promise_fr) BETWEEN 1 AND 160),  -- phrase shown in the app; empty = the one of the app
    promise_en    TEXT CHECK (length(promise_en) BETWEEN 1 AND 160),
    created_at    TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK ((promise_fr IS NULL) = (promise_en IS NULL)),
    -- A typing mistake is refused here, before any phone can read it.
    CHECK (CASE kind
        WHEN 'off' THEN target = ''
        WHEN 'link' THEN target GLOB 'https://?*.?*' AND target NOT GLOB '*[ @]*' AND length(target) <= 500
        WHEN 'email' THEN target GLOB '?*@?*.?*' AND target NOT GLOB '*[ ?&]*' AND length(target) <= 254
        ELSE target NOT GLOB '*[^0-9]*' AND target NOT GLOB '0*' AND length(target) BETWEEN 8 AND 15 END)
);

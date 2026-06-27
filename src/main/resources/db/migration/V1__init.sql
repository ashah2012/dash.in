CREATE EXTENSION IF NOT EXISTS citext;

-- users
CREATE TABLE app_user (
    id            BIGSERIAL PRIMARY KEY,
    email         CITEXT UNIQUE NOT NULL,
    password_hash TEXT,                          -- null if SSO-only
    plan_tier     TEXT NOT NULL DEFAULT 'free',  -- free | pro | team
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- the links
CREATE TABLE link (
    id          BIGSERIAL PRIMARY KEY,
    short_key   TEXT UNIQUE NOT NULL,
    long_url    TEXT NOT NULL,
    user_id     BIGINT REFERENCES app_user(id),  -- null for anon links
    domain_id   BIGINT,                          -- FK added once custom_domain table exists
    title       TEXT,
    is_active   BOOLEAN NOT NULL DEFAULT true,
    expires_at  TIMESTAMPTZ,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_link_short_key ON link(short_key);
CREATE INDEX idx_link_user ON link(user_id);

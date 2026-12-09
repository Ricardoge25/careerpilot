-- Users who can sign in to CareerPilot.
CREATE TABLE users (
    id            BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_users_email UNIQUE (email),
    -- Emails are stored in lowercase so the unique constraint ignores case
    CONSTRAINT ck_users_email_lowercase CHECK (email = lower(email))
);
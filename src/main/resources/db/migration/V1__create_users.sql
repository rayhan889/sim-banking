CREATE TABLE users (
    id             UUID PRIMARY KEY,
    email          VARCHAR(254) NOT NULL UNIQUE CHECK (email = lower(email)),
    password_hash  VARCHAR(100) NOT NULL,
    role           VARCHAR(20)  NOT NULL CHECK (role IN ('CUSTOMER', 'TELLER', 'ADMIN', 'AUDITOR')),
    status         VARCHAR(20)  NOT NULL CHECK (status IN ('ACTIVE', 'LOCKED')),
    failed_logins  INTEGER      NOT NULL DEFAULT 0 CHECK (failed_logins >= 0),
    locked_until   TIMESTAMPTZ,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

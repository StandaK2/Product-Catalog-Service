CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE product
(
    id               UUID         NOT NULL PRIMARY KEY,
    gold_id          TEXT         NOT NULL,
    long_name        TEXT         NOT NULL,
    short_name       TEXT         NOT NULL,
    unit_type        TEXT         NOT NULL,
    healthy_category TEXT         NOT NULL,
    created_at       TIMESTAMPTZ  NOT NULL,
    updated_at       TIMESTAMPTZ  NOT NULL,
    deleted_at       TIMESTAMPTZ,
    version          BIGINT       NOT NULL DEFAULT 0
);

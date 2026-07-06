CREATE TABLE category_baselines (
    id                      BIGSERIAL PRIMARY KEY,
    hts_prefix              VARCHAR(4) NOT NULL UNIQUE,
    baseline_unit_value     NUMERIC(14, 2) NOT NULL CHECK (baseline_unit_value > 0),
    description             VARCHAR(255) NOT NULL
);

CREATE TABLE watchlist_countries (
    id          BIGSERIAL PRIMARY KEY,
    country     VARCHAR(2) NOT NULL UNIQUE,
    reason      VARCHAR(255) NOT NULL,
    active      BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE SEQUENCE manifest_entry_seq START WITH 4;

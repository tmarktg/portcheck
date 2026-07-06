CREATE TABLE officers (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(64) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    role            VARCHAR(20) NOT NULL CHECK (role IN ('OFFICER', 'SUPERVISOR')),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE importers (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(255) NOT NULL,
    ein             VARCHAR(20) NOT NULL UNIQUE,
    country         VARCHAR(2) NOT NULL,
    bond_status     VARCHAR(20) NOT NULL CHECK (bond_status IN ('ACTIVE', 'EXPIRED', 'NONE'))
);

CREATE TABLE entry_manifests (
    id              BIGSERIAL PRIMARY KEY,
    entry_number    VARCHAR(30) NOT NULL UNIQUE,
    importer_id     BIGINT NOT NULL REFERENCES importers (id),
    port_code       VARCHAR(10) NOT NULL,
    arrival_date    DATE NOT NULL,
    declared_value  NUMERIC(14, 2) NOT NULL CHECK (declared_value >= 0),
    status          VARCHAR(20) NOT NULL CHECK (status IN
                        ('FILED', 'SCREENING', 'FLAGGED', 'CLEARED', 'HELD', 'RELEASED')),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_entry_manifests_status ON entry_manifests (status);
CREATE INDEX idx_entry_manifests_port_code ON entry_manifests (port_code);
CREATE INDEX idx_entry_manifests_importer_id ON entry_manifests (importer_id);

CREATE TABLE line_items (
    id                  BIGSERIAL PRIMARY KEY,
    manifest_id         BIGINT NOT NULL REFERENCES entry_manifests (id) ON DELETE CASCADE,
    hts_code            VARCHAR(12) NOT NULL,
    description         VARCHAR(500) NOT NULL,
    quantity            INTEGER NOT NULL CHECK (quantity > 0),
    declared_value      NUMERIC(14, 2) NOT NULL CHECK (declared_value >= 0),
    country_of_origin   VARCHAR(2) NOT NULL
);

CREATE INDEX idx_line_items_manifest_id ON line_items (manifest_id);

CREATE TABLE risk_flags (
    id                      BIGSERIAL PRIMARY KEY,
    manifest_id             BIGINT NOT NULL REFERENCES entry_manifests (id) ON DELETE CASCADE,
    rule_id                 VARCHAR(100) NOT NULL,
    severity                VARCHAR(10) NOT NULL CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH')),
    reason                  VARCHAR(500) NOT NULL,
    resolved                BOOLEAN NOT NULL DEFAULT FALSE,
    resolved_by_officer_id  BIGINT REFERENCES officers (id),
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_risk_flags_manifest_id ON risk_flags (manifest_id);
CREATE INDEX idx_risk_flags_resolved ON risk_flags (resolved);

CREATE TABLE review_actions (
    id              BIGSERIAL PRIMARY KEY,
    manifest_id     BIGINT NOT NULL REFERENCES entry_manifests (id) ON DELETE CASCADE,
    officer_id      BIGINT NOT NULL REFERENCES officers (id),
    decision        VARCHAR(20) NOT NULL CHECK (decision IN ('CLEAR', 'HOLD', 'REQUEST_INFO')),
    justification   VARCHAR(1000) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_review_actions_manifest_id ON review_actions (manifest_id);

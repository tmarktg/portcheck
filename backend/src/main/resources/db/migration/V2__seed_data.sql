INSERT INTO officers (username, password_hash, role) VALUES
    ('jsmith', 'placeholder-hash-officer', 'OFFICER'),
    ('mgarcia', 'placeholder-hash-supervisor', 'SUPERVISOR');

INSERT INTO importers (name, ein, country, bond_status) VALUES
    ('Acme Import Co.', '12-3456789', 'US', 'ACTIVE'),
    ('Pacific Rim Trading Ltd.', '98-7654321', 'CN', 'ACTIVE'),
    ('Nordic Freight AS', '55-1122334', 'NO', 'EXPIRED');

INSERT INTO entry_manifests (entry_number, importer_id, port_code, arrival_date, declared_value, status) VALUES
    ('E-2026-000001', 1, '2704', '2026-06-20', 45000.00, 'CLEARED'),
    ('E-2026-000002', 2, '2704', '2026-06-25', 128500.00, 'FLAGGED'),
    ('E-2026-000003', 3, '1601', '2026-07-01', 9800.00, 'FILED');

INSERT INTO line_items (manifest_id, hts_code, description, quantity, declared_value, country_of_origin) VALUES
    (1, '8471.30.01', 'Laptop computers', 100, 45000.00, 'US'),
    (2, '6109.10.00', 'Cotton knit t-shirts', 5000, 12500.00, 'CN'),
    (2, '8517.12.00', 'Cellular phones', 200, 116000.00, 'CN'),
    (3, '0901.21.00', 'Roasted coffee', 400, 9800.00, 'NO');

INSERT INTO risk_flags (manifest_id, rule_id, severity, reason, resolved, resolved_by_officer_id) VALUES
    (2, 'VALUE_DEVIATION', 'HIGH', 'Declared unit value for cellular phones deviates >60% from category baseline', FALSE, NULL),
    (2, 'ORIGIN_WATCHLIST', 'MEDIUM', 'Country of origin CN present on active watch-config list', FALSE, NULL);

-- created_at is relative to now() (not a fixed past date) so it's always
-- after entry_manifests.created_at's own now()-based default, regardless of
-- when this migration actually runs — otherwise the F5 report's
-- time-to-decision calculation goes negative for this seeded row.
INSERT INTO review_actions (manifest_id, officer_id, decision, justification, created_at) VALUES
    (1, 1, 'CLEAR', 'Declared values consistent with prior filings from this importer', now() + interval '18 hours');

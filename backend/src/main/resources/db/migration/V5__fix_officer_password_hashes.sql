-- Phase 1 seeded officers with literal placeholder strings instead of real
-- password hashes, so login could never succeed. Both seeded officers get
-- the same BCrypt hash for the demo password "portcheck-demo-2026" (dev/demo
-- credentials only, documented in README.md — not a real secret).
UPDATE officers SET password_hash = '$2y$10$6XBURzkiNH3jW7kV1dZT7OBXXcG/uQ1jNMjQK5Kf0jlHIRAYM/EK.'
WHERE username IN ('jsmith', 'mgarcia');

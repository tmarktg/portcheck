#!/bin/sh
# Files a manifest via PortCheck's SOAP broker interface (F4) to prove the
# legacy-broker channel works end-to-end. Requires the backend to be running
# (e.g. `docker compose up`).
set -eu

SCRIPT_DIR=$(cd "$(dirname "$0")" && pwd)
BACKEND_URL=${BACKEND_URL:-http://localhost:8081}

RESPONSE=$(curl -s -X POST "$BACKEND_URL/ws" \
    -H 'Content-Type: text/xml;charset=UTF-8' \
    -H 'SOAPAction: ""' \
    --data-binary "@${SCRIPT_DIR}/submit-manifest-request.xml")

if command -v xmllint >/dev/null 2>&1; then
    echo "$RESPONSE" | xmllint --format -
else
    echo "$RESPONSE"
fi

#!/usr/bin/env bash
set -euo pipefail
TOKEN="${TOKEN:-$(bash scripts/get-token.sh)}"
for path in /actuator/health /api/suppliers/products /api/orders /api/deliveries; do
  echo "=== $path ==="
  curl -sS -o /tmp/prak8-response -w 'HTTP %{http_code}
' -H "Authorization: Bearer $TOKEN" "http://localhost:18080$path" || true
  head -c 500 /tmp/prak8-response; echo; echo
done

#!/usr/bin/env bash
set -euo pipefail
TOKEN="${TOKEN:-$(bash scripts/get-token.sh)}"
BASE=http://localhost:18080
RID="failure-demo-$(date +%s)"
echo 'Stopping Supplier Service for a controlled failure test'
docker compose stop supplier-service
sleep 3
echo 'Calling Order Service through Gateway: expected HTTP 503 (bounded Feign timeout + Retry/CircuitBreaker fallback)'
curl -i -sS -X POST "$BASE/api/orders" -H "Authorization: Bearer $TOKEN" -H "X-Request-ID: $RID" -H 'Content-Type: application/json' -d '{"supplierProductId":1,"quantity":1,"customerName":"Failure Test","deliveryAddress":"Test address"}' || true
echo 'Restoring Supplier Service'
docker compose start supplier-service

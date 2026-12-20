#!/usr/bin/env bash
set -euo pipefail
TOKEN="${TOKEN:-$(bash scripts/get-token.sh)}"
RID="${REQUEST_ID:-prak8-demo-001}"
BASE="http://localhost:18080"
echo "Request ID: $RID"
echo "1) Supplier catalog"
curl -fsS -H "Authorization: Bearer $TOKEN" -H "X-Request-ID: $RID" "$BASE/api/suppliers/products" | python3 -m json.tool
echo "2) Create order: seeded product id 1, quantity 1"
curl -i -sS -X POST "$BASE/api/orders" -H "Authorization: Bearer $TOKEN" -H "X-Request-ID: $RID" -H 'Content-Type: application/json' -d '{"supplierProductId":1,"quantity":1,"customerName":"Иван Петров","deliveryAddress":"Москва, ул. Тверская, 10"}'
echo
echo "Wait a few seconds for Kafka consumer, then check delivery list"
sleep 4
curl -fsS -H "Authorization: Bearer $TOKEN" -H "X-Request-ID: $RID" "$BASE/api/deliveries" | python3 -m json.tool

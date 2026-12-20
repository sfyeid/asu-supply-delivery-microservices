#!/usr/bin/env bash
set -euo pipefail
curl -fsS -X POST http://localhost:18090/realms/delivery/protocol/openid-connect/token   -H 'Content-Type: application/x-www-form-urlencoded'   -d 'grant_type=client_credentials'   -d 'client_id=delivery-gateway'   -d 'client_secret=delivery-secret'   | python3 -c 'import json,sys; print(json.load(sys.stdin)["access_token"])'

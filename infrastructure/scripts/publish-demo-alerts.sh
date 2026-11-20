#!/usr/bin/env bash
set -euo pipefail

count="${1:-25}"
delay_seconds="${2:-0}"
rules=(HIGH_AMOUNT CARD_TESTING IMPOSSIBLE_TRAVEL VELOCITY_SPIKE NEW_MERCHANT_COUNTRY)
script_directory="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

generate_events() {
  for ((index = 1; index <= count; index++)); do
    event_id="$(uuidgen | tr '[:upper:]' '[:lower:]')"
    transaction_reference="$(uuidgen | tr '[:upper:]' '[:lower:]')"
    card_id="$(printf 'card-%04d' $((RANDOM % 40)))"
    rule_id="${rules[$((RANDOM % ${#rules[@]}))]}"
    risk_score="0.$((50 + RANDOM % 50))"
    event_time="$(date -u +%Y-%m-%dT%H:%M:%S.000Z)"
    printf '%s|{"schemaVersion":1,"eventId":"%s","transactionReference":"%s","cardId":"%s","riskScore":%s,"ruleId":"%s","eventTime":"%s"}\n' \
      "$card_id" "$event_id" "$transaction_reference" "$card_id" "$risk_score" "$rule_id" "$event_time"
    if [[ "$delay_seconds" != "0" ]]; then
      sleep "$delay_seconds"
    fi
  done
}

generate_events | docker compose -f "$script_directory/../docker-compose.yml" exec -T kafka \
  kafka-console-producer --bootstrap-server localhost:9092 --topic alerts \
  --property parse.key=true --property key.separator='|'

echo "Published $count alert events to the alerts topic."

#!/usr/bin/env bash

set -euo pipefail

BOOKING_BASE_URL="${BOOKING_BASE_URL:-http://localhost:8082}"
DRIVER_BASE_URL="${DRIVER_BASE_URL:-http://localhost:8081}"
BOOK_ENDPOINT="${BOOKING_BASE_URL}/api/rides/book"
CB_ENDPOINT="${BOOKING_BASE_URL}/api/rides/resilience/circuit-breaker"
BH_ENDPOINT="${BOOKING_BASE_URL}/api/rides/resilience/bulkhead"

REQUEST_BODY='{"riderName":"Ada","pickupLocation":"Campus","dropoffLocation":"Library"}'

cleanup() {
  curl -s -X DELETE "${DRIVER_BASE_URL}/mock/driver/control/reset" >/dev/null || true
}

trap cleanup EXIT

print_section() {
  printf '\n== %s ==\n' "$1"
}

fail() {
  echo "ERROR: $1" >&2
  exit 1
}

require_service() {
  local name="$1"
  local url="$2"

  if ! curl -fsS "$url" >/dev/null; then
    fail "${name} is not reachable at ${url}"
  fi
}

extract_json_field() {
  local json="$1"
  local field="$2"

  if command -v jq >/dev/null 2>&1; then
    jq -r ".${field}" <<<"$json"
  else
    sed -nE "s/.*\"${field}\":\"?([^\",}]+)\"?.*/\\1/p" <<<"$json"
  fi
}

book_once() {
  curl -s -X POST "$BOOK_ENDPOINT" \
    -H "Content-Type: application/json" \
    -d "$REQUEST_BODY"
}

print_section "Pre-flight checks"
require_service "Booking service" "${BOOKING_BASE_URL}/actuator/health"
require_service "Mock driver service" "${DRIVER_BASE_URL}/actuator/health"
cleanup

print_section "Circuit breaker scenario"
curl -fsS -X POST "${DRIVER_BASE_URL}/mock/driver/control/failure?enabled=true" >/dev/null

for _ in $(seq 1 10); do
  response="$(book_once)"
  status="$(extract_json_field "$response" "status")"
  echo "booking status: ${status}"
done

cb_snapshot="$(curl -fsS "$CB_ENDPOINT")"
cb_state="$(extract_json_field "$cb_snapshot" "state")"
echo "circuit breaker after 10 failures: ${cb_snapshot}"
[[ "$cb_state" == "OPEN" ]] || fail "Expected circuit breaker to be OPEN after 10 forced failures"

fast_fail_response="$(book_once)"
fast_fail_status="$(extract_json_field "$fast_fail_response" "status")"
echo "fast-fail response: ${fast_fail_response}"
[[ "$fast_fail_status" == "DRIVER_SERVICE_UNAVAILABLE" ]] || fail "Expected fast-fail status DRIVER_SERVICE_UNAVAILABLE"

curl -fsS -X POST "${DRIVER_BASE_URL}/mock/driver/control/failure?enabled=false" >/dev/null
echo "Waiting 15 seconds for OPEN -> HALF_OPEN transition..."
sleep 16

probe_one="$(book_once)"
probe_two="$(book_once)"
probe_three="$(book_once)"
echo "half-open probe 1: ${probe_one}"
echo "half-open probe 2: ${probe_two}"
echo "half-open probe 3: ${probe_three}"

recovery_snapshot="$(curl -fsS "$CB_ENDPOINT")"
recovery_state="$(extract_json_field "$recovery_snapshot" "state")"
echo "circuit breaker after recovery probes: ${recovery_snapshot}"
[[ "$recovery_state" == "CLOSED" ]] || fail "Expected circuit breaker to recover to CLOSED after successful half-open probes"

print_section "Bulkhead scenario"
cleanup
curl -fsS -X POST "${DRIVER_BASE_URL}/mock/driver/control/slow?enabled=true" >/dev/null

tmp_dir="$(mktemp -d)"

for i in $(seq 1 8); do
  (
    curl -s -X POST "$BOOK_ENDPOINT" \
      -H "Content-Type: application/json" \
      -d "{\"riderName\":\"Rider-${i}\",\"pickupLocation\":\"Campus-${i}\",\"dropoffLocation\":\"Library-${i}\"}" \
      >"${tmp_dir}/response-${i}.json"
  ) &
done

wait

bh_snapshot="$(curl -fsS "$BH_ENDPOINT")"
echo "bulkhead snapshot: ${bh_snapshot}"

capacity_exceeded_count=0
other_count=0

for file in "${tmp_dir}"/response-*.json; do
  response="$(cat "$file")"
  status="$(extract_json_field "$response" "status")"
  echo "$(basename "$file"): ${response}"
  if [[ "$status" == "CAPACITY_EXCEEDED" ]]; then
    capacity_exceeded_count=$((capacity_exceeded_count + 1))
  else
    other_count=$((other_count + 1))
  fi
done

rm -rf "$tmp_dir"

[[ "$capacity_exceeded_count" -eq 3 ]] || fail "Expected exactly 3 CAPACITY_EXCEEDED responses, got ${capacity_exceeded_count}"
[[ "$other_count" -eq 5 ]] || fail "Expected exactly 5 accepted requests, got ${other_count}"

cleanup
print_section "All resilience checks passed"

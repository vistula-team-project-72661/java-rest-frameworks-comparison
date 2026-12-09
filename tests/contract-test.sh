#!/usr/bin/env bash
# Shared contract test for the Task API.
# The SAME requests and expected status codes are checked against every framework.
#
# Usage:
#   bash tests/contract-test.sh http://localhost:8081      # Spring Boot
#   bash tests/contract-test.sh http://localhost:8082      # Quarkus
#   bash tests/contract-test.sh http://localhost:8083      # Micronaut
#   bash tests/contract-test.sh http://localhost:8084      # Javalin
#
# Requires only bash and curl (both are on macOS and Linux by default).

BASE_URL="${1:-http://localhost:8081}"
API="$BASE_URL/api/tasks"
PASSED=0
FAILED=0
BODY_FILE="$(mktemp)"
HEADERS_FILE="$(mktemp)"
trap 'rm -f "$BODY_FILE" "$HEADERS_FILE"' EXIT

# request METHOD URL [JSON_BODY]  -> sets STATUS, BODY and HEADERS
request() {
    local method="$1" url="$2" data="$3"
    if [ -n "$data" ]; then
        STATUS=$(curl -s -o "$BODY_FILE" -D "$HEADERS_FILE" -w '%{http_code}' \
            -X "$method" -H 'Content-Type: application/json' --data "$data" "$url")
    else
        STATUS=$(curl -s -o "$BODY_FILE" -D "$HEADERS_FILE" -w '%{http_code}' -X "$method" "$url")
    fi
    BODY="$(cat "$BODY_FILE")"
    HEADERS="$(cat "$HEADERS_FILE")"
}

# check NAME EXPECTED_STATUS [TEXT_THAT_MUST_BE_IN_BODY]
check() {
    local name="$1" expected="$2" text="$3"
    if [ "$STATUS" != "$expected" ]; then
        echo "FAIL  $name: expected HTTP $expected, got $STATUS. Body: $BODY"
        FAILED=$((FAILED + 1))
    elif [ -n "$text" ] && ! printf '%s' "$BODY" | grep -q -- "$text"; then
        echo "FAIL  $name: HTTP $STATUS but body does not contain [$text]. Body: $BODY"
        FAILED=$((FAILED + 1))
    else
        echo "PASS  $name (HTTP $STATUS)"
        PASSED=$((PASSED + 1))
    fi
}

echo "Contract test against $BASE_URL"
echo "----------------------------------------------"

if ! curl -s -o /dev/null "$API"; then
    echo "Cannot connect to $API - is the application running?"
    exit 2
fi

# 1. list all tasks (sample data)
request GET "$API"
check "GET /api/tasks returns the sample tasks" 200 "Learn REST basics"

# 2. one task by id
request GET "$API/1"
check "GET /api/tasks/1 returns task 1" 200 "Learn REST basics"

# 3. filter by status
request GET "$API?completed=false"
check "GET /api/tasks?completed=false returns open tasks" 200 "Compare Java frameworks"
if printf '%s' "$BODY" | grep -q "Learn REST basics"; then
    echo "FAIL  filter: a completed task appeared in completed=false"
    FAILED=$((FAILED + 1))
else
    echo "PASS  filter excludes completed tasks"
    PASSED=$((PASSED + 1))
fi

# 4. create
request POST "$API" '{"title":"Contract test task","description":"created by the test","completed":false}'
check "POST /api/tasks creates a task" 201 "Contract test task"
if printf '%s' "$HEADERS" | grep -qi '^location:'; then
    echo "PASS  POST returns a Location header"
    PASSED=$((PASSED + 1))
else
    echo "FAIL  POST did not return a Location header"
    FAILED=$((FAILED + 1))
fi
NEW_ID=$(printf '%s' "$BODY" | sed -E 's/.*"id"[[:space:]]*:[[:space:]]*([0-9]+).*/\1/')
echo "      created task id = $NEW_ID"

# 5. read the created task
request GET "$API/$NEW_ID"
check "GET the created task" 200 "Contract test task"

# 6. validation errors
request POST "$API" '{"title":"","description":"no title"}'
check "POST with empty title returns 400" 400 '"error"'

request POST "$API" '{"description":"title is missing"}'
check "POST without title returns 400" 400 '"error"'

request POST "$API" '{ this is not json'
check "POST with invalid JSON returns 400" 400

# 7. update
request PUT "$API/$NEW_ID" '{"title":"Contract test task (updated)","description":"updated","completed":true}'
check "PUT updates the task" 200 "updated"

request PUT "$API/$NEW_ID" '{"title":"   "}'
check "PUT with blank title returns 400" 400 '"error"'

request PUT "$API/999999" '{"title":"Does not exist"}'
check "PUT unknown id returns 404" 404 '"error"'

# 8. delete
request DELETE "$API/$NEW_ID"
check "DELETE the task returns 204" 204

request GET "$API/$NEW_ID"
check "GET deleted task returns 404" 404 '"error"'

request DELETE "$API/$NEW_ID"
check "DELETE again returns 404" 404 '"error"'

echo "----------------------------------------------"
echo "Result for $BASE_URL: $PASSED passed, $FAILED failed"
[ "$FAILED" -eq 0 ]

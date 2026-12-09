#!/usr/bin/env bash
# Runs the shared contract test against all four running applications.
# Start the four projects first (see README.md), then:
#   bash tests/contract-test-all.sh

DIR="$(cd "$(dirname "$0")" && pwd)"
TOTAL_FAILED=0

for entry in "Spring Boot|8081" "Quarkus|8082" "Micronaut|8083" "Javalin|8084"; do
    name="${entry%%|*}"
    port="${entry##*|}"
    echo
    echo "=============== $name (port $port) ==============="
    if bash "$DIR/contract-test.sh" "http://localhost:$port"; then
        echo ">>> $name: ALL CHECKS PASSED"
    else
        echo ">>> $name: SOME CHECKS FAILED"
        TOTAL_FAILED=$((TOTAL_FAILED + 1))
    fi
done

echo
if [ "$TOTAL_FAILED" -eq 0 ]; then
    echo "All four implementations satisfy the same API contract."
else
    echo "$TOTAL_FAILED implementation(s) did not pass. See the output above."
    exit 1
fi

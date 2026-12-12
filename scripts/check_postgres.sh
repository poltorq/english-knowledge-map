#!/usr/bin/env bash
set -euo pipefail

cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../backend"
./gradlew bootJar --no-daemon

jar_path=$(find build/libs -maxdepth 1 -type f -name '*.jar' ! -name '*-plain.jar' -print -quit)
if [[ -z "$jar_path" ]]; then
    echo 'Spring Boot JAR was not built' >&2
    exit 1
fi

port=${SERVER_PORT:-8080}
log_path=$(mktemp)
java -jar "$jar_path" --server.address=127.0.0.1 --server.port="$port" >"$log_path" 2>&1 &
app_pid=$!

cleanup() {
    kill "$app_pid" 2>/dev/null || true
    wait "$app_pid" 2>/dev/null || true
    rm -f "$log_path"
}
trap cleanup EXIT

for ((attempt = 0; attempt < 30; attempt++)); do
    if ! kill -0 "$app_pid" 2>/dev/null; then
        break
    fi
    if response=$(curl --fail --silent --max-time 2 "http://127.0.0.1:$port/actuator/health/database") &&
            [[ "$response" == '{"status":"UP"}' ]]; then
        echo 'PostgreSQL health check passed'
        exit 0
    fi
    sleep 1
done

echo 'The backend did not report a healthy PostgreSQL connection' >&2
cat "$log_path" >&2
exit 1

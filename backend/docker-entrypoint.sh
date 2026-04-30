#!/bin/sh
set -eu

DB_HOST="${DB_HOST:-db}"
DB_PORT="${DB_PORT:-3306}"
DB_WAIT_TIMEOUT="${DB_WAIT_TIMEOUT:-90}"

echo "Waiting for database at ${DB_HOST}:${DB_PORT}..."
elapsed=0
while ! nc -z "$DB_HOST" "$DB_PORT"; do
  elapsed=$((elapsed + 2))
  if [ "$elapsed" -ge "$DB_WAIT_TIMEOUT" ]; then
    echo "Database was not reachable after ${DB_WAIT_TIMEOUT}s. Starting app anyway; container restart policy will retry if needed."
    break
  fi
  sleep 2
done

exec java -jar app.jar

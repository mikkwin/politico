#!/usr/bin/env bash
set -euo pipefail

HOST="${HOST:-localhost}"
PORT="${PORT:-5005}"

if ! command -v jdb >/dev/null 2>&1; then
  echo "jdb was not found in PATH. Install a JDK (for example Temurin 25) and ensure jdb is available."
  exit 1
fi

echo "Attaching jdb to ${HOST}:${PORT}..."
echo "This requires the Paper server to already be running with JDWP enabled."
echo "Example JVM flags: -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:${PORT}"
echo "If your server is in another folder, keep it running and point your IDE at host=${HOST}, port=${PORT}."
exec jdb -attach ${HOST}:${PORT}

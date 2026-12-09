#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEFAULT_SERVER_DIR="${PROJECT_ROOT}/server-data"
SERVER_DIR="${1:-${SERVER_DIR:-${DEFAULT_SERVER_DIR}}}"
PAPER_VERSION="${PAPER_VERSION:-1.21.4}"
DEBUG_PORT="${DEBUG_PORT:-5005}"
PAPER_JAR="${PAPER_JAR:-}"
PLUGIN_JAR="${PROJECT_ROOT}/build/libs/politico-1.0.0.jar"
PLUGIN_DEST="${SERVER_DIR}/plugins/politico.jar"

if [[ ! -d "${SERVER_DIR}" ]]; then
  mkdir -p "${SERVER_DIR}"
fi

if [[ -z "${PAPER_JAR}" ]]; then
  if [[ -f "${SERVER_DIR}/paper.jar" ]]; then
    PAPER_JAR="${SERVER_DIR}/paper.jar"
  elif compgen -G "${SERVER_DIR}/*.jar" > /dev/null; then
    PAPER_JAR="$(ls "${SERVER_DIR}"/*.jar | head -n 1)"
  fi
fi

if [[ ! -f "${PAPER_JAR}" ]]; then
  echo "Downloading Paper ${PAPER_VERSION} to ${SERVER_DIR}/paper.jar..."
  mkdir -p "${SERVER_DIR}"
  PAPER_BUILD_NUM=$(curl -fsSL "https://api.papermc.io/v2/projects/paper/versions/${PAPER_VERSION}" | python3 -c 'import json,sys; data=json.load(sys.stdin); print(data["builds"][-1])')
  PAPER_JAR="${SERVER_DIR}/paper.jar"
  curl -fsSL "https://api.papermc.io/v2/projects/paper/versions/${PAPER_VERSION}/builds/${PAPER_BUILD_NUM}/downloads/paper-${PAPER_VERSION}-${PAPER_BUILD_NUM}.jar" -o "${PAPER_JAR}"
fi

if [[ ! -f "${PLUGIN_JAR}" ]]; then
  echo "Building plugin jar..."
  cd "${PROJECT_ROOT}"
  ./gradlew --no-daemon shadowJar
fi

mkdir -p "${SERVER_DIR}/plugins"
cp -f "${PLUGIN_JAR}" "${PLUGIN_DEST}"

if [[ ! -f "${SERVER_DIR}/eula.txt" ]]; then
  printf '%s\n' 'eula=true' > "${SERVER_DIR}/eula.txt"
fi

if [[ ! -f "${SERVER_DIR}/server.properties" ]]; then
  printf '%s\n' 'server-port=25565' > "${SERVER_DIR}/server.properties"
fi

echo "Using server directory: ${SERVER_DIR}"
echo "Starting Paper server with JDWP debug on localhost:${DEBUG_PORT}"
echo "Attach your IDE to host=localhost, port=${DEBUG_PORT}"
exec java \
  -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:${DEBUG_PORT} \
  -jar "${PAPER_JAR}" \
  --nogui \
  --universe "${SERVER_DIR}" \
  --world-container "${SERVER_DIR}"

#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

JAR="target/university-information-system.jar"
if [[ ! -f "$JAR" ]]; then
  mvn -B -ntp package
fi
exec java -jar "$JAR" "$@"

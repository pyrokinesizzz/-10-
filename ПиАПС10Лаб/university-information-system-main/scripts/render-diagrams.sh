#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
export PLANTUML_LIMIT_SIZE="${PLANTUML_LIMIT_SIZE:-12000}"

if [[ -n "${PLANTUML_JAR:-}" ]]; then
  java -jar "$PLANTUML_JAR" -tpng docs/diagrams/*.puml
  java -jar "$PLANTUML_JAR" -tsvg docs/diagrams/*.puml
elif command -v plantuml >/dev/null 2>&1; then
  plantuml -tpng docs/diagrams/*.puml
  plantuml -tsvg docs/diagrams/*.puml
else
  echo "PlantUML не найден. Установите plantuml или задайте PLANTUML_JAR." >&2
  exit 1
fi

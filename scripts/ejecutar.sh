#!/usr/bin/env bash
# Arranca LoyaltyAccess.
#
#   scripts/ejecutar.sh --local   # base de datos H2 en memoria, sin credenciales
#   scripts/ejecutar.sh           # Supabase: carga ~/.config/loyaltyaccess/env
#
# Requiere Java 21. Si existe ~/.local/jdk, lo usa automáticamente.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

JDK="$(ls -d "$HOME"/.local/jdk/*/Contents/Home 2>/dev/null | head -1 || true)"
[ -n "$JDK" ] && export JAVA_HOME="$JDK"

if [ "${1:-}" = "--local" ]; then
  exec sh ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
fi

ENV_FILE="$HOME/.config/loyaltyaccess/env"
if [ ! -f "$ENV_FILE" ]; then
  echo "No existe $ENV_FILE. Usa --local o crea el archivo con las variables de Supabase."
  exit 1
fi
# shellcheck disable=SC1090
source "$ENV_FILE"
if [[ "${SUPABASE_DB_URL:-}" == *"<"* ]] || [ -z "${SUPABASE_DB_URL:-}" ]; then
  echo "Revisa $ENV_FILE: SUPABASE_DB_URL todavía tiene marcadores o está vacía."
  exit 1
fi
exec sh ./mvnw spring-boot:run

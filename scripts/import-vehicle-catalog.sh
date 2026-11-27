#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DATA_DIR="$ROOT_DIR/backend/data/vehicles"
PDF="$DATA_DIR/anexo15-rmf-2026.pdf"
TEXT="$DATA_DIR/anexo15-rmf-2026.txt"
SAT_URL="https://www.sat.gob.mx/minisitio/NormatividadRMFyRGCE/documentos2026/rmf/compiladas/Compilado_DecimaSegunda_Modificacion_Anexo_15_RMF2022-28122025.pdf"

command -v pdftotext >/dev/null || { echo "Se requiere pdftotext para extraer la capa de texto del PDF SAT." >&2; exit 1; }
mkdir -p "$DATA_DIR"
curl --fail --location --retry 2 --output "$PDF" "$SAT_URL"
pdftotext -enc UTF-8 -layout "$PDF" "$TEXT"
cd "$ROOT_DIR"
SERVER_PORT=0 "$ROOT_DIR/backend/gradlew" -p "$ROOT_DIR/backend" bootRun --args="--spring.main.web-application-type=none --import-sat-text=backend/data/vehicles/anexo15-rmf-2026.txt --vehicle-catalog-version=RMF-2026-12a"
echo "Importación SAT finalizada. Verifica: SELECT COUNT(*) FROM vehicle_catalog;"

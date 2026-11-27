#!/usr/bin/env bash
set -euo pipefail

# Uses a caller-provided short-lived JWT; no credentials or secrets are stored here.
API_BASE="${API_BASE:-http://localhost:8082/api}"
: "${DEMO_SEED_TOKEN:?Exporta DEMO_SEED_TOKEN con un JWT de Administrador o Recepcionista.}"
: "${DEMO_SEED_BRANCH_ID:?Exporta DEMO_SEED_BRANCH_ID con el id del taller destino.}"

require() { command -v "$1" >/dev/null || { echo "Falta el comando requerido: $1" >&2; exit 1; }; }
require curl
require jq
require base64

photo_file="$(mktemp /tmp/taller-demo-client-XXXXXX.png)"
cleanup() { rm -f "$photo_file"; }
trap cleanup EXIT

# PNG 1x1 local para satisfacer la validacion multipart sin agregar archivos al repositorio.
printf '%s' 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVQIHWP4z8DwHwAFgAI/ScLr8QAAAABJRU5ErkJggg==' | base64 -d >"$photo_file"

auth=(-H "Authorization: Bearer $DEMO_SEED_TOKEN")
postal="$(curl -fsS "${auth[@]}" "$API_BASE/postal/postal-codes/01000")"
settlement_id="$(jq -r '.[0].settlementId // empty' <<<"$postal")"
state_code="$(jq -r '.[0].stateCode // empty' <<<"$postal")"
municipality_code="$(jq -r '.[0].municipalityCode // empty' <<<"$postal")"
state="$(jq -r '.[0].state // empty' <<<"$postal")"
municipality="$(jq -r '.[0].municipality // empty' <<<"$postal")"
neighborhood="$(jq -r '.[0].settlement // empty' <<<"$postal")"
[[ -n "$settlement_id" && -n "$state_code" && -n "$municipality_code" ]] || { echo "No fue posible resolver el CP 01000." >&2; exit 1; }

for number in $(seq -w 1 10); do
  response_file="$(mktemp /tmp/taller-demo-response-XXXXXX.json)"
  status="$(curl -sS -o "$response_file" -w '%{http_code}' "${auth[@]}" -X POST "$API_BASE/clients" \
    -F "branchId=$DEMO_SEED_BRANCH_ID" \
    -F "firstName=Demo" -F "paternalSurname=Operativo" -F "maternalSurname=Fase$number" \
    -F "curp=DEMX800101HDFABC$number" -F "rfc=DEMO800101A$number" \
    -F "alternateContactName=Contacto Demo $number" -F "birthDate=1980-01-01" \
    -F "personalPhone=55123456$number" -F "workPhone=" \
    -F "email=demo.fase07.$number@example.test" -F "workEmail=" \
    -F "street=Insurgentes" -F "streetType=" -F "streetCode=" -F "streetSource=MANUAL" \
    -F "exteriorNumber=$number" -F "interiorNumber=" \
    -F "neighborhood=$neighborhood" -F "municipality=$municipality" -F "state=$state" \
    -F "postalCode=01000" -F "stateCode=$state_code" -F "municipalityCode=$municipality_code" -F "settlementId=$settlement_id" \
    -F "photo=@$photo_file;type=image/png")"
  if [[ "$status" == "201" ]]; then
    echo "Creado: Demo Operativo Fase$number"
  else
    echo "No creado (HTTP $status): $(jq -r '.message // "respuesta no JSON"' "$response_file" 2>/dev/null || true)" >&2
  fi
  rm -f "$response_file"
done

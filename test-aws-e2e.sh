#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://54.172.254.8/api/v1/franchises}"
SWAGGER_URL="${SWAGGER_URL:-http://54.172.254.8/swagger-ui.html}"

if ! command -v jq >/dev/null 2>&1; then
  echo "Error: jq no está instalado. Instálalo con: brew install jq"
  exit 1
fi

MISSING_FRANCHISE="FR_00000000-0000-0000-0000-000000000000"
MISSING_BRANCH="BR_00000000-0000-0000-0000-000000000000"
MISSING_PRODUCT="PR_00000000-0000-0000-0000-000000000000"

REPORT_ROWS=""
PASS_COUNT=0
FAIL_COUNT=0

record_result() {
  local step="$1"
  local method="$2"
  local endpoint="$3"
  local expected="$4"
  local actual="$5"
  local detail="$6"
  local status="PASS"

  if [[ "$actual" -eq "$expected" ]]; then
    PASS_COUNT=$((PASS_COUNT + 1))
  else
    status="FAIL"
    FAIL_COUNT=$((FAIL_COUNT + 1))
  fi

  REPORT_ROWS="${REPORT_ROWS}| ${step} | \`${method} ${endpoint}\` | \`${expected}\` | \`${actual}\` | ${status} | ${detail} |\n"
}

check_step() {
  local step="$1"
  local method="$2"
  local endpoint="$3"
  local expected="$4"
  local detail="$5"

  echo ""
  echo "------------------------------------------------------------"
  echo "▶ ${step}"
  echo "  ${method} ${endpoint}"
  echo "  HTTP ${HTTP_CODE} (esperado: ${expected})"
  if [[ -n "$HTTP_BODY" ]]; then
    echo "$HTTP_BODY" | jq . 2>/dev/null || echo "$HTTP_BODY"
  fi

  if [[ "$HTTP_CODE" -eq "$expected" ]]; then
    echo "  ✅ PASS"
    record_result "$step" "$method" "$endpoint" "$expected" "$HTTP_CODE" "$detail"
  else
    echo "  ❌ FAIL (continúa ejecutando el resto)"
    record_result "$step" "$method" "$endpoint" "$expected" "$HTTP_CODE" "Unexpected status"
  fi
}

request() {
  local method="$1"
  local url="$2"
  local data="${3:-}"

  local response
  if [[ -n "$data" ]]; then
    response=$(curl -sS -w "\n%{http_code}" -X "$method" "$url" \
      -H "Content-Type: application/json" \
      -d "$data")
  else
    response=$(curl -sS -w "\n%{http_code}" -X "$method" "$url")
  fi

  HTTP_CODE=$(echo "$response" | tail -n1)
  HTTP_BODY=$(echo "$response" | sed '$d')
}

print_report() {
  echo ""
  echo "============================================================"
  echo "### Resultados E2E Completos en AWS (${BASE_URL})"
  echo ""
  echo "**Resumen:** ${PASS_COUNT} PASS | ${FAIL_COUNT} FAIL"
  echo ""
  echo "| Paso | Endpoint | Esperado | Recibido | Estado | Detalle |"
  echo "|---|---|---|---|---|---|"
  printf "%b" "$REPORT_ROWS"
  echo "============================================================"
}

echo "=== Iniciando pruebas E2E completas en AWS ==="
echo "API Base URL : $BASE_URL"
echo "Swagger UI   : $SWAGGER_URL"

TS=$(date +%s)

# 0. Swagger UI
HTTP_CODE=$(curl -sS -o /dev/null -w "%{http_code}" -L "$SWAGGER_URL")
HTTP_BODY=""
check_step "0. Swagger UI disponible" "GET" "/swagger-ui.html" 200 "Documentación accesible"

# ============================================================
# FRANQUICIAS
# ============================================================
F1_NAME="Frisby AWS E2E ${TS}"
request POST "$BASE_URL" "{\"name\": \"  ${F1_NAME}  \"}"
check_step "1. Crear franquicia (con trim)" "POST" "/franchises" 201 "Franquicia 1 creada"
F1_ID=$(echo "$HTTP_BODY" | jq -r '.result.id // empty')

F2_NAME="Crepes AWS E2E ${TS}"
request POST "$BASE_URL" "{\"name\": \"${F2_NAME}\"}"
check_step "2. Crear segunda franquicia" "POST" "/franchises" 201 "Franquicia 2 creada (para colisión)"
F2_ID=$(echo "$HTTP_BODY" | jq -r '.result.id // empty')

request POST "$BASE_URL" '{"name": "   "}'
check_step "3. Crear franquicia nombre en blanco" "POST" "/franchises" 400 "Validación @NotBlank"

request POST "$BASE_URL" "{\"name\": \"$(echo "$F1_NAME" | tr '[:upper:]' '[:lower:]')\"}"
check_step "4. Crear franquicia duplicada (case-insensitive)" "POST" "/franchises" 409 "DuplicateResourceException"

F1_NEW_NAME="Frisby Updated ${TS}"
request PATCH "$BASE_URL/$F1_ID/name" "{\"name\": \"  ${F1_NEW_NAME}  \"}"
check_step "5. Renombrar franquicia" "PATCH" "/franchises/{id}/name" 200 "Nombre actualizado con trim"

request PATCH "$BASE_URL/$F1_ID/name" "{\"name\": \"$(echo "$F1_NEW_NAME" | tr '[:upper:]' '[:lower:]')\"}"
check_step "6. Renombrar franquicia mismo nombre distinto case" "PATCH" "/franchises/{id}/name" 200 "Idempotente sobre sí misma"

request PATCH "$BASE_URL/$F1_ID/name" "{\"name\": \"${F2_NAME}\"}"
check_step "7. Renombrar franquicia a nombre existente" "PATCH" "/franchises/{id}/name" 409 "Conflicto con franquicia 2"

request PATCH "$BASE_URL/$F1_ID/name" '{"name": ""}'
check_step "8. Renombrar franquicia nombre vacío" "PATCH" "/franchises/{id}/name" 400 "Validación @NotBlank"

request PATCH "$BASE_URL/$MISSING_FRANCHISE/name" '{"name": "No Existe"}'
check_step "9. Renombrar franquicia inexistente" "PATCH" "/franchises/{missing}/name" 404 "Franchise not found"

# ============================================================
# SUCURSALES
# ============================================================
request POST "$BASE_URL/$F1_ID/branches" '{"name": "Sede El Poblado"}'
check_step "10. Crear sucursal 1" "POST" "/franchises/{id}/branches" 201 "Sucursal 1 creada"
B1_ID=$(echo "$HTTP_BODY" | jq -r '.result.id // empty')

request POST "$BASE_URL/$F1_ID/branches" '{"name": "Sede Envigado"}'
check_step "11. Crear sucursal 2" "POST" "/franchises/{id}/branches" 201 "Sucursal 2 creada (para colisión)"
B2_ID=$(echo "$HTTP_BODY" | jq -r '.result.id // empty')

request POST "$BASE_URL/$F1_ID/branches" '{"name": ""}'
check_step "12. Crear sucursal nombre vacío" "POST" "/franchises/{id}/branches" 400 "Validación @NotBlank"

request PATCH "$BASE_URL/$F1_ID/branches/$B1_ID/name" '{"name": "  Sede Laureles  "}'
check_step "13. Renombrar sucursal" "PATCH" "/.../branches/{bId}/name" 200 "Sucursal renombrada con trim"

request PATCH "$BASE_URL/$F1_ID/branches/$B1_ID/name" '{"name": "sede laureles"}'
check_step "14. Renombrar sucursal mismo nombre distinto case" "PATCH" "/.../branches/{bId}/name" 200 "Idempotente sobre sí misma"

request PATCH "$BASE_URL/$F1_ID/branches/$B1_ID/name" '{"name": "sede envigado"}'
check_step "15. Renombrar sucursal a nombre existente" "PATCH" "/.../branches/{bId}/name" 409 "Conflicto con sucursal 2"

request PATCH "$BASE_URL/$F1_ID/branches/$MISSING_BRANCH/name" '{"name": "Sede Fantasma"}'
check_step "16. Renombrar sucursal inexistente" "PATCH" "/.../branches/{missing}/name" 404 "Branch not found"

# ============================================================
# PRODUCTOS (INDIVIDUAL + STOCK + RENAME)
# ============================================================
request POST "$BASE_URL/$F1_ID/branches/$B1_ID/products" '{"name": "Combo Chuleta", "stock": 20}'
check_step "17. Agregar producto individual" "POST" "/.../products" 201 "Producto creado"
P1_ID=$(echo "$HTTP_BODY" | jq -r '.result.id // empty')

request POST "$BASE_URL/$F1_ID/branches/$B1_ID/products" '{"name": "Producto Cero", "stock": 0}'
check_step "18. Agregar producto con stock 0 (borde)" "POST" "/.../products" 201 "Stock 0 permitido"
P2_ID=$(echo "$HTTP_BODY" | jq -r '.result.id // empty')

request POST "$BASE_URL/$F1_ID/branches/$B1_ID/products" '{"name": "Stock Malo", "stock": -5}'
check_step "19. Agregar producto con stock negativo" "POST" "/.../products" 400 "Validación @Min(0)"

request PATCH "$BASE_URL/$F1_ID/branches/$B1_ID/products/$P1_ID/stock" '{"stock": 75}'
check_step "20. Actualizar stock de producto" "PATCH" "/.../products/{pId}/stock" 200 "Stock actualizado a 75"

request PATCH "$BASE_URL/$F1_ID/branches/$B1_ID/products/$P1_ID/stock" '{"stock": -1}'
check_step "21. Actualizar stock negativo" "PATCH" "/.../products/{pId}/stock" 400 "Validación @Min(0)"

request PATCH "$BASE_URL/$F1_ID/branches/$B1_ID/products/$P1_ID/name" '{"name": "  Combo Especial  "}'
check_step "22. Renombrar producto" "PATCH" "/.../products/{pId}/name" 200 "Renombrado con trim"

request PATCH "$BASE_URL/$F1_ID/branches/$B1_ID/products/$P1_ID/name" '{"name": "combo especial"}'
check_step "23. Renombrar producto mismo nombre distinto case" "PATCH" "/.../products/{pId}/name" 200 "Idempotente sobre sí mismo"

request PATCH "$BASE_URL/$F1_ID/branches/$B1_ID/products/$P1_ID/name" '{"name": "producto cero"}'
check_step "24. Renombrar producto a nombre existente" "PATCH" "/.../products/{pId}/name" 409 "Conflicto con producto 2"

request PATCH "$BASE_URL/$F1_ID/branches/$B1_ID/products/$P1_ID/name" '{"name": "   "}'
check_step "25. Renombrar producto nombre en blanco" "PATCH" "/.../products/{pId}/name" 400 "Validación @NotBlank"

request PATCH "$BASE_URL/$F1_ID/branches/$B1_ID/products/$MISSING_PRODUCT/name" '{"name": "Fantasma"}'
check_step "26. Renombrar producto inexistente" "PATCH" "/.../products/{missing}/name" 404 "Product not found"

# ============================================================
# BATCH ADD PRODUCTS
# ============================================================
request POST "$BASE_URL/$F1_ID/branches/$B1_ID/products/batch" '{
  "products": [
    { "name": "  Gaseosa  ", "stock": 100 },
    { "name": "Papas Grandes", "stock": 50 }
  ]
}'
check_step "27. Agregar lote válido (batch)" "POST" "/.../products/batch" 201 "2 productos creados con trim"
BATCH_FIRST_ID=$(echo "$HTTP_BODY" | jq -r '.result[0].id // empty')

request POST "$BASE_URL/$F1_ID/branches/$B1_ID/products/batch" '{"products": []}'
check_step "28. Batch con lista vacía" "POST" "/.../products/batch" 400 "Validación @NotEmpty"

request POST "$BASE_URL/$F1_ID/branches/$B1_ID/products/batch" '{
  "products": [
    { "name": "Arepas", "stock": 10 },
    { "name": "arepas", "stock": 20 }
  ]
}'
check_step "29. Batch con duplicados internos" "POST" "/.../products/batch" 409 "Case-insensitive dentro del batch"

request POST "$BASE_URL/$F1_ID/branches/$B1_ID/products/batch" '{
  "products": [
    { "name": "Ensalada", "stock": 10 },
    { "name": "GASEOSA", "stock": 30 }
  ]
}'
check_step "30. Batch con conflicto existente (rollback)" "POST" "/.../products/batch" 409 "No debe persistir Ensalada"

request POST "$BASE_URL/$F1_ID/branches/$MISSING_BRANCH/products/batch" '{
  "products": [
    { "name": "Jugo", "stock": 20 }
  ]
}'
check_step "31. Batch en sucursal inexistente" "POST" "/.../branches/{missing}/products/batch" 404 "Branch not found"

# ============================================================
# CONSULTA TOP STOCK Y BORRADO
# ============================================================
request GET "$BASE_URL/$F1_ID/max-stock-products"
check_step "32. Consultar max stock por sucursal" "GET" "/franchises/{id}/max-stock-products" 200 "Consulta exitosa"

request GET "$BASE_URL/$MISSING_FRANCHISE/max-stock-products"
check_step "33. Max stock franquicia inexistente" "GET" "/franchises/{missing}/max-stock-products" 404 "Franchise not found"

request DELETE "$BASE_URL/$F1_ID/branches/$B1_ID/products/$BATCH_FIRST_ID"
check_step "34. Eliminar producto" "DELETE" "/.../products/{pId}" 204 "Producto eliminado"

request DELETE "$BASE_URL/$F1_ID/branches/$B1_ID/products/$BATCH_FIRST_ID"
check_step "35. Eliminar mismo producto otra vez" "DELETE" "/.../products/{pId}" 404 "Ya no existe (404)"

print_report

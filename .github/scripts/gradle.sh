#!/usr/bin/env bash
# Corre Gradle y, si falla, convierte los errores en avisos visibles en el pull request:
# cada error de Kotlin queda marcado en su archivo y línea, y el resumen de Gradle como error general.
set -uo pipefail

registro="$(mktemp)"
./gradlew --console=plain "$@" 2>&1 | tee "$registro"
estado=${PIPESTATUS[0]}

if [ "$estado" -ne 0 ]; then
  raiz="$(pwd)/"
  # Errores de Kotlin: "e: file:///ruta/Archivo.kt:12:5 Mensaje"
  grep -E '^e: file://' "$registro" | head -50 | while IFS= read -r linea; do
    resto="${linea#e: file://}"
    ruta="${resto%%:*}"; resto="${resto#*:}"
    fila="${resto%%:*}"; resto="${resto#*:}"
    resto="${resto#*[0-9] }"
    echo "::error file=${ruta#"$raiz"},line=${fila}::${resto}"
  done
  # Resumen de Gradle: el bloque "What went wrong", en una sola anotación.
  resumen="$(awk '/^\* What went wrong:/{p=1;next} /^\* Try:/{p=0} p' "$registro" | head -40)"
  if [ -n "$resumen" ]; then
    resumen="${resumen//'%'/'%25'}"
    resumen="${resumen//$'\r'/}"
    resumen="${resumen//$'\n'/'%0A'}"
    echo "::error title=Gradle falló::${resumen}"
  fi
fi
rm -f "$registro"
exit "$estado"

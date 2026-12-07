#!/usr/bin/env bash
# ============================================================
#  Demostracion del proyecto (Equipo 9) en Linux
#  Uso: scripts/demo_linux.sh <comando> [hilos]
#    revisar       Java, espacio y archivos
#    compilar      compila el proyecto (una vez, o tras git pull)
#    muestra       crea la muestra de ~100 mil registros desde el completo
#    interactivo   version secuencial pidiendo los datos en consola
#    ambas [n]     secuencial y concurrente con la muestra (n hilos, 4 por defecto)
#    verificar     compara las salidas de "ambas"
#    errores       muestra el log con lineas invalidas
#    completo [n]  dataset completo, concurrente (n hilos, 8 por defecto)
#  Rutas: se pueden cambiar con variables, p. ej.
#    DATOS=~/datos scripts/demo_linux.sh revisar
#  Las clases y los resultados quedan en ~/demo_pa (fuera del repositorio).
# ============================================================
set -u
REPO="${REPO:-$(cd "$(dirname "$0")/.." && pwd)}"
DATOS="${DATOS:-$HOME/Proyecto_Final_PA}"
COMPLETO="${COMPLETO:-$DATOS/tedsa_puf_2006_2023.csv}"
MUESTRA="${MUESTRA:-$DATOS/tedsa_muestra_100k.csv}"
DEMO="${DEMO:-$HOME/demo_pa}"; mkdir -p "$DEMO"
OUT="$DEMO/out"; RES="$DEMO/resultados"; TMPJ="$DEMO/tmp"
mkdir -p "$RES" "$TMPJ"

# Java 19 o mas reciente (JDK=/ruta/al/jdk para forzar uno)
if [ -n "${JDK:-}" ]; then JAVA="$JDK/bin/java"; JAVAC="$JDK/bin/javac"; else JAVA=java; JAVAC=javac; fi
version_java() { "$JAVA" -version 2>&1 | awk -F'"' '/version/{print $2}' | cut -d. -f1; }
# La carpeta temporal de los fragmentos va junto al demo y no en /tmp,
# porque el dataset completo ocupa ~5 GB al dividirse.
J() { "$JAVA" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Djava.io.tmpdir="$TMPJ" -cp "$OUT" "$@"; }

case "${1:-}" in
  revisar)
    echo "== Java"; "$JAVA" -version 2>&1 | head -1
    v=$(version_java); if [ -z "$v" ] || [ "$v" -lt 19 ]; then echo "   FALTA Java 19 o mas reciente (hay: ${v:-ninguno})"; else echo "   OK (Java $v)"; fi
    "$JAVAC" -version >/dev/null 2>&1 && echo "   javac OK" || echo "   FALTA javac (instalar un JDK, no solo el JRE)"
    echo "== Memoria"; free -h | awk 'NR<=2'
    echo "== Espacio libre"; df -h "$DEMO" "$DATOS" 2>/dev/null | awk 'NR==1 || !seen[$0]++'
    echo "== Archivos"
    for f in "$REPO/ProyectoPA" "$COMPLETO" "$MUESTRA"; do [ -e "$f" ] && echo "   OK  $f" || echo "   NO  $f"; done
    command -v python3 >/dev/null && echo "   OK  python3" || echo "   NO  python3 (solo para verificar)"
    ;;
  compilar)
    rm -rf "$OUT"; mkdir -p "$OUT"
    find "$REPO/ProyectoPA/comun/src" "$REPO/ProyectoPA/secuencial/src" "$REPO/ProyectoPA/concurrente/src" -name '*.java' > "$DEMO/fuentes.txt"
    "$JAVAC" -encoding UTF-8 -d "$OUT" @"$DEMO/fuentes.txt" && echo "Listo: $(wc -l < "$DEMO/fuentes.txt") archivos compilados en $OUT"
    ;;
  muestra)
    [ -f "$COMPLETO" ] || { echo "No esta $COMPLETO"; exit 1; }
    awk 'NR==1 || NR%330==0' "$COMPLETO" > "$MUESTRA" && echo "Muestra: $(( $(wc -l < "$MUESTRA") - 1 )) registros en $MUESTRA (esperado: 99839)"
    ;;
  interactivo)
    echo "Sugerido -> archivo: $MUESTRA | columnas: 1,20,25 | criterio: col25 = 2 | carpeta: $RES"
    J secuencial.Main
    ;;
  ambas)
    h="${2:-4}"
    echo "===== SECUENCIAL (muestra, col25 = 2) ====="
    J secuencial.Main "$MUESTRA" "$RES/muestra_sec.csv" "$RES/muestra_sec.log" "1,20,25" "col25 = 2"
    echo; echo "===== CONCURRENTE (muestra, col25 = 2, $h hilos) ====="
    J concurrente.Main "$MUESTRA" "$RES/muestra_con.csv" "$RES/muestra_con.log" "1,20,25" "col25 = 2" "$h"
    echo; echo "Esperado en ambas: 99,839 procesados y 34,654 aceptados."
    ;;
  verificar)
    python3 "$REPO/scripts/verificar_equivalencia.py" "$RES/muestra_sec.csv" "$RES/muestra_con.csv" \
      --logs "$RES/muestra_sec.log" "$RES/muestra_con.log" --esperados 34654
    ;;
  errores)
    J concurrente.Main "$REPO/data/test_compatibilidad.csv" "$RES/errores_salida.csv" "$RES/errores.log" "*" "col3 >= 25" 2
    echo; echo "----- Log de errores -----"; cat "$RES/errores.log"
    ;;
  completo)
    h="${2:-8}"
    echo "Dataset completo (32,947,133 registros), $h hilos. Tarda varios minutos."
    J concurrente.Main "$COMPLETO" "$RES/completo_con.csv" "$RES/completo_con.log" "1,20,25" "col25 = 2" "$h"
    echo "Esperado: 11,526,593 aceptados (igual que el codebook)."
    ;;
  *) sed -n '2,17p' "$0" ;;
esac

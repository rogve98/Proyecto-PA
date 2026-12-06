"""
Verifica que la versión secuencial y la concurrente produjeron lo mismo.

Compara:
  1. El archivo de salida: mismo encabezado y mismos registros. El orden no
     importa, porque con hilos los registros se escriben en otro orden.
  2. El log de errores: mismas líneas (número, registro y motivo), en cualquier orden.
  3. Opcional: dos archivos de estadísticas (texto o CSV) idénticos.
  4. Opcional: que la salida tenga un número esperado de registros
     (por ejemplo, la frecuencia que reporta el codebook).

Funciona con archivos de millones de líneas sin cargarlos en memoria:
para la salida calcula una "huella" que no depende del orden (la suma de
un hash de cada línea), así que solo guarda dos números por archivo.

Uso:
  python verificar_equivalencia.py SALIDA_SEC SALIDA_CON
        [--logs LOG_SEC LOG_CON]
        [--estadisticas EST_SEC EST_CON]
        [--esperados N]

Ejemplo:
  python verificar_equivalencia.py sec/salida.csv con/salida.csv ^
         --logs sec/errores.log con/errores.log --esperados 11526593

Solo usa la biblioteca estándar de Python. Termina con código 0 si todo
coincide y con 1 si algo difiere.
"""

import argparse
import hashlib
import sys
from collections import Counter

MODULO = 2 ** 64


def huella_csv(ruta):
    """Devuelve (encabezado, número de registros, huella independiente del orden)."""
    total = 0
    suma = 0
    with open(ruta, "r", encoding="utf-8", newline="") as archivo:
        encabezado = archivo.readline().rstrip("\r\n")
        for linea in archivo:
            linea = linea.rstrip("\r\n")
            digest = hashlib.blake2b(linea.encode("utf-8"), digest_size=8).digest()
            suma = (suma + int.from_bytes(digest, "big")) % MODULO
            total += 1
    return encabezado, total, suma


def entradas_log(ruta):
    """
    Lee el formato de ErrorLogger:
        Linea: N
        Registro: ...
        Motivo: ...
        ----------------------------------------
    y devuelve un Counter de tuplas (N, registro, motivo).
    """
    entradas = Counter()
    actual = {}
    with open(ruta, "r", encoding="utf-8", newline="") as archivo:
        for linea in archivo:
            linea = linea.rstrip("\r\n")
            for campo in ("Linea", "Registro", "Motivo"):
                prefijo = campo + ": "
                if linea.startswith(prefijo):
                    actual[campo] = linea[len(prefijo):]
            if linea.startswith("-----"):
                entradas[(actual.get("Linea"), actual.get("Registro"), actual.get("Motivo"))] += 1
                actual = {}
    return entradas


def leer_texto(ruta):
    with open(ruta, "r", encoding="utf-8", newline="") as archivo:
        return [linea.rstrip("\r\n") for linea in archivo]


def reportar(nombre, correcto, detalle=""):
    estado = "COINCIDE" if correcto else "DIFIERE"
    print(f"[{estado}] {nombre}" + (f": {detalle}" if detalle else ""))
    return correcto


def main():
    parser = argparse.ArgumentParser(description="Compara las salidas de la versión secuencial y la concurrente.")
    parser.add_argument("salida_secuencial")
    parser.add_argument("salida_concurrente")
    parser.add_argument("--logs", nargs=2, metavar=("LOG_SEC", "LOG_CON"))
    parser.add_argument("--estadisticas", nargs=2, metavar=("EST_SEC", "EST_CON"))
    parser.add_argument("--esperados", type=int, help="número esperado de registros en la salida")
    args = parser.parse_args()

    todo_bien = True

    enc_s, n_s, h_s = huella_csv(args.salida_secuencial)
    enc_c, n_c, h_c = huella_csv(args.salida_concurrente)
    todo_bien &= reportar("Encabezado de salida", enc_s == enc_c, enc_s if enc_s == enc_c else f"{enc_s!r} vs {enc_c!r}")
    todo_bien &= reportar("Número de registros de salida", n_s == n_c, f"{n_s:,} vs {n_c:,}")
    todo_bien &= reportar("Contenido de la salida (sin importar el orden)", h_s == h_c)
    if args.esperados is not None:
        todo_bien &= reportar("Registros esperados", n_s == args.esperados == n_c,
                              f"esperados {args.esperados:,}; secuencial {n_s:,}; concurrente {n_c:,}")

    if args.logs:
        log_s = entradas_log(args.logs[0])
        log_c = entradas_log(args.logs[1])
        faltan = log_s - log_c
        sobran = log_c - log_s
        detalle = f"{sum(log_s.values()):,} vs {sum(log_c.values()):,} entradas"
        if faltan or sobran:
            detalle += f"; solo en secuencial: {sum(faltan.values())}, solo en concurrente: {sum(sobran.values())}"
        todo_bien &= reportar("Log de errores", not faltan and not sobran, detalle)

    if args.estadisticas:
        est_s = leer_texto(args.estadisticas[0])
        est_c = leer_texto(args.estadisticas[1])
        detalle = ""
        if est_s != est_c:
            for i, (a, b) in enumerate(zip(est_s, est_c), start=1):
                if a != b:
                    detalle = f"primera diferencia en la línea {i}: {a!r} vs {b!r}"
                    break
            else:
                detalle = f"longitudes distintas: {len(est_s)} vs {len(est_c)} líneas"
        todo_bien &= reportar("Estadísticas", est_s == est_c, detalle)

    print("\nResultado:", "las dos versiones son equivalentes." if todo_bien else "HAY DIFERENCIAS.")
    sys.exit(0 if todo_bien else 1)


if __name__ == "__main__":
    main()

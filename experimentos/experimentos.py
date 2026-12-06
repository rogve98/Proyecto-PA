"""Experimentos de rendimiento Java. Ejecutar desde ProyectoPA (Python 3)."""
import argparse
import csv
import math
import re
import subprocess
from pathlib import Path


def extraer(patron, texto):
    coincidencia = re.search(patron, texto, re.MULTILINE)
    if not coincidencia:
        raise RuntimeError('No se encontro en la salida: ' + patron)
    return coincidencia.groups()


def ejecutar(args, carpeta, nombre, hilos=None):
    destino = carpeta / nombre
    destino.mkdir()
    secuencial = nombre == 'secuencial'
    clase = 'secuencial.Main' if secuencial else 'concurrente.Main'
    salida = destino / 'salida.csv'
    log = destino / 'errores.log'
    comando = ['java', '-Dfile.encoding=UTF-8', '-Dstdout.encoding=UTF-8',
               '-Dstderr.encoding=UTF-8', '-Duser.language=en', '-Duser.country=US',
               '-cp', str(args.classpath), clase, str(args.entrada),
               str(salida), str(log), args.columnas, args.criterio]
    if hilos is not None:
        comando.append(str(hilos))
    print('Ejecutando ' + nombre + '...', flush=True)
    reporte = destino / 'reporte.txt'
    with reporte.open('wb') as archivo:
        subprocess.run(comando, stdout=archivo, stderr=subprocess.STDOUT, check=True)
    texto = reporte.read_text(encoding='utf-8', errors='replace')
    if secuencial:
        hilos = 1
        contadores = tuple(int(extraer(p, texto)[0]) for p in (
            r'^Registros procesados:\s*(\d+)', r'^Registros aceptados:\s*(\d+)',
            r'^Registros descartados:\s*(\d+)', r'^Registros inv.lidos:\s*(\d+)'))
        segundos = float(extraer(r'^Tiempo total:\s*([\d.eE+-]+) segundos', texto)[0])
    else:
        reales = int(extraer(r'^Hilos solicitados:\s*(\d+)', texto)[0])
        if hilos is not None and reales != hilos:
            raise RuntimeError('Numero de hilos diferente del solicitado')
        hilos = reales
        contadores = tuple(map(int, extraer(
            r'ResultadoProcesamiento\[procesados=(\d+), aceptados=(\d+), descartados=(\d+), invalidos=(\d+)\]', texto)))
        segundos = float(extraer(r'^Tiempo total \(s\):\s*([\d.eE+-]+)', texto)[0])
    if not math.isfinite(segundos) or segundos <= 0:
        raise RuntimeError('Tiempo de procesamiento invalido')
    if contadores[0] != sum(contadores[1:]):
        raise RuntimeError('Contadores inconsistentes')
    if not salida.is_file() or not log.is_file():
        raise RuntimeError('Faltan archivos de salida')
    frecuencias = salida.with_name(salida.name + '.frecuencias.csv')
    print(f'  {hilos} hilo(s): {segundos:.6f} s; {contadores[0]/segundos:.2f} registros/s', flush=True)
    return hilos, segundos, contadores, frecuencias


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('entrada', type=Path)
    parser.add_argument('resultados', type=Path, help='Carpeta nueva para resultados')
    parser.add_argument('--columnas', default='1,25,26,27')
    parser.add_argument('--criterio', default='col25 = 2')
    parser.add_argument('--classpath', type=Path, default=Path('out'))
    parser.add_argument('--max-multiplo', type=int, default=6, choices=range(1, 7))
    args = parser.parse_args()
    args.entrada = args.entrada.resolve(strict=True)
    if not args.entrada.is_file():
        parser.error('La entrada debe ser un archivo CSV')
    args.classpath = args.classpath.resolve(strict=True)
    args.resultados.mkdir(parents=True, exist_ok=False)
    with (args.resultados / 'rendimiento.csv').open('w', newline='', encoding='utf-8') as archivo:
        tabla = csv.writer(archivo)
        tabla.writerow(['estrategia', 'hilos_solicitados', 'segundos', 'procesados',
                        'aceptados', 'descartados', 'invalidos', 'registros_por_segundo',
                        'aceleracion', 'eficiencia_porcentaje'])
        archivo.flush()
        _, base, esperados, frecuencias_base = ejecutar(args, args.resultados, 'secuencial')
        tabla.writerow(['secuencial', 1, base, *esperados, esperados[0]/base, 1, 100])
        archivo.flush()
        n = None
        for multiplo in range(1, args.max_multiplo + 1):
            hilos, segundos, contadores, frecuencias = ejecutar(
                args, args.resultados, f'concurrente_{multiplo}n',
                None if n is None else multiplo*n)
            if n is None:
                n = hilos
            if contadores != esperados:
                raise RuntimeError('Los contadores no coinciden con la version secuencial')
            if frecuencias_base.exists() != frecuencias.exists() or (
                frecuencias_base.exists() and frecuencias_base.read_bytes() != frecuencias.read_bytes()):
                raise RuntimeError('Las frecuencias no coinciden con la version secuencial')
            aceleracion = base / segundos
            tabla.writerow(['concurrente', hilos, segundos, *contadores,
                            contadores[0]/segundos, aceleracion, 100*aceleracion/hilos])
            archivo.flush()
    print('Resultados: ' + str(args.resultados / 'rendimiento.csv'), flush=True)
    print('Contadores y frecuencias coinciden. Falta comparar los registros y logs completos.')


if __name__ == '__main__':
    try:
        main()
    except (OSError, RuntimeError, subprocess.CalledProcessError) as error:
        raise SystemExit('Error: ' + str(error) + '. Revisar reporte.txt de la ejecucion.')

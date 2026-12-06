# Reporte y presentación — Proyecto final de Programación Avanzada

Proyecto de Overleaf sincronizado con GitHub. En `main.tex` se elige qué PDF se genera:
`\presentacionfalse` (reporte) o `\presentaciontrue` (diapositivas).

## Archivos

| Archivo | Contenido |
|---|---|
| `main.tex` | Elige reporte o presentación. |
| `comun.tex` | Datos del proyecto, tablas, diagramas y gráficas compartidas. **Aquí se llenan nombre del profesor, número de equipo y la tabla de tiempos.** |
| `portada.tex` | Portada del reporte con los logos de la UNAM y del IIMAS. |
| `documento_teds.tex` | Reporte. |
| `presentacion_teds.tex` | Diapositivas (ahora con logos en la portada). |
| `apendice_diccionario.tex` | Las 62 columnas (`colN`) y los códigos de la sustancia primaria, tomados de `docs/diccionario_datos.md` del repositorio del código. |
| `figuras/` | Escudo de la UNAM y logo del IIMAS. |
| `datos/frecuencias_por_anio.csv` | Proporción anual por sustancia (mismo formato que `Estadigrafo.guardarFrecuenciasPorAnio`). |
| `datos/tiempos.csv` | Mediciones de tiempo: `hilos,tiempo_s` (vacío hasta tener las corridas). |

## Partes que el equipo debe escribir o completar

- `\pend{...}` → texto rojo entre corchetes: dato corto pendiente (número de equipo, profesor, URLs, valores de la tabla de rendimiento).
- `\porredactar{...}` → recuadro dorado **POR REDACTAR (equipo)**: lo de adentro es una guía de qué escribir en esa sección, no es texto para el reporte. Al terminar la sección se borra el recuadro.
- Para la versión final: en `comun.tex` cambiar `\mostrarnotastrue` por `\mostrarnotasfalse` (se ocultan todos los recuadros) y buscar con Ctrl+F que no quede ningún `\pend`.
- Gráfica de tiempos: llenar `datos/tiempos.csv` y `\FilasRendimiento`, y poner `\tiemposlistostrue` en `comun.tex`.

Los párrafos que ya existían se dejaron sin cambios.

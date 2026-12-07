# Reporte y presentación — Proyecto final de Programación Avanzada (Equipo 9)

Esta carpeta es la misma en dos lugares, con el mismo contenido:

- el proyecto de Overleaf **Proyecto_Final_PA** (sincronizado con `quetzalx/Proyecto_Final_PA`), y
- la carpeta `Reporte/` del repositorio del código (`rogve98/Proyecto-PA`).

En `main.tex` se elige qué PDF se genera: `\presentacionfalse` (reporte) o `\presentaciontrue` (presentación final).
Compilar con pdfLaTeX.

## Archivos

| Archivo | Contenido |
|---|---|
| `main.tex` | Elige reporte o presentación. |
| `comun.tex` | Datos del proyecto, tablas, diagramas y gráficas que comparten el reporte y la presentación. |
| `portada.tex` | Portada del reporte (escudo de la UNAM y logo del Posgrado). |
| `documento_teds.tex` | Reporte. |
| `apendice_diccionario.tex` | Apéndice: las 62 columnas (`colN`) y los códigos de la sustancia primaria. |
| `presentacion_teds_final.tex` | Presentación de la exposición: introducción, objetivos, metodología, uso, evaluación, resultados y conclusiones. |
| `presentacion_teds_inicial.tex` | Presentación del avance (24 de noviembre), se conserva como referencia. |
| `figuras/` | Escudo de la UNAM y logo del Posgrado UNAM. |
| `datos/tiempos.csv` | Tiempos medidos con el dataset completo (`hilos,tiempo_s`). |
| `datos/frecuencias_por_anio.csv` | Frecuencias y proporciones por año y sustancia (`Estadigrafo.guardarFrecuenciasPorAnio`). |
| `pdf/` | Solo en el repositorio del código: los PDF compilados del reporte y la presentación. |

Las cifras de la tabla de rendimiento (`\FilasRendimiento`) y de la gráfica de tiempos vienen de la misma corrida, y la presentación las toma de `comun.tex`; si se cambian ahí, cambian en los dos documentos.

## Marcas

- `\pend{...}`: dato pendiente (texto rojo). Ya no queda ninguno.
- `\porredactar{...}`: recuadro de guía para el equipo. Ya no queda ninguno; `\mostrarnotasfalse` en `comun.tex` los apaga todos.

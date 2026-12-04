# Proyecto-PA
En este repositorio se encuentra el desarrollo de proyecto de Programación Avanzada que consiste en el procesamiento concurrente de registros de admisiones a tratamiento por consumo de sustancias mediante Java.

## Módulo estadístico (`comun.estadistica`)

### `Estadigrafo`

Recibe registros completos del CSV con la interfaz acordada:

| Método | Qué hace |
|---|---|
| `Estadigrafo(encabezado, columnaSustancia, columnaAnio, otrasColumnas...)` | Indica qué columnas se analizan (índices desde 0). |
| `registrar(String[] registro)` | Procesa un registro. |
| `combinar(Estadigrafo otro)` | Une los resultados parciales de otro Worker. |
| `topSustancias(n)` / `topSustancias(anio, n)` | Las n sustancias más frecuentes, en general o en un año. |
| `frecuenciasPorAnio()` | Año → (sustancia → frecuencia). |
| `getSustancia()`, `getAnio()`, `getColumna(i)` | Frecuencias absolutas y relativas y estadísticas de cada columna. |
| `reporte()` | Texto con el top 3 general, el top 3 por año y el resumen de cada columna. |
| `guardarFrecuenciasPorAnio(ruta)` | CSV (año, sustancia, frecuencia, proporción) para graficar. |

`Estadigrafo.indice(encabezado, "SUB1")` obtiene el índice de una columna por su nombre.

En la versión concurrente cada Worker crea su propio `Estadigrafo`, lo llena con `registrar()` y lo devuelve; el Manager los une con `combinar()`. Por eso la clase no necesita sincronización.

### `EstadisticaColumna`

Resume una sola columna: conteos de válidos y faltantes, frecuencias absolutas y relativas, moda y, si es numérica, media, desviación estándar, coeficiente de variación, cuartiles y percentiles. `Estadigrafo` usa una por cada columna que analiza.

### Notas

- Los códigos `-9` y el campo vacío se cuentan como faltantes (`EstadisticaColumna.FALTANTES_TEDS`). Para otro CSV se pueden pasar otros códigos al constructor.
- En TEDS la mayoría de las columnas son códigos de categoría (por ejemplo, `SUB1` = 2 es alcohol), así que para el análisis conviene usar frecuencias y proporciones; la media de un código no tiene interpretación directa.
- Las pruebas están en `EstadigrafoTest` y `EstadisticaColumnaTest`; se ejecutan desde la carpeta `ProyectoPA`, igual que las demás.

# Proyecto-PA
En este repositorio se encuentra el desarrollo de proyecto de Programación Avanzada que consiste en el procesamiento concurrente de registros de admisiones a tratamiento por consumo de sustancias mediante Java.

Sitio donde se obtuvo el dataset: https://www.samhsa.gov/data/data-we-collect/teds-treatment-episode-data-set/datafiles/teds-a-2006-2023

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

## Dataset y verificación

- **Diccionario de datos:** [`docs/diccionario_datos.md`](docs/diccionario_datos.md) tiene las 62 columnas numeradas como `colN` (las que se usan en el criterio de búsqueda), sus códigos y las frecuencias que reporta el codebook de SAMHSA para el archivo completo (32,947,133 registros). Esas frecuencias sirven para comprobar resultados; por ejemplo, `col25 = 2` (`SUB1` = alcohol) debe aceptar 11,526,593 registros.
- **Equivalencia entre versiones:** `scripts/verificar_equivalencia.py` compara la salida, el log y las estadísticas de la versión secuencial y de la concurrente, sin importar el orden de los registros:

```
python scripts/verificar_equivalencia.py salida_secuencial.csv salida_concurrente.csv --logs errores_secuencial.log errores_concurrente.log --esperados 11526593
```

# Proyecto-PA
En este repositorio se encuentra el desarrollo de proyecto de Programación Avanzada que consiste en el procesamiento concurrente de registros de admisiones a tratamiento por consumo de sustancias mediante Java.

## Módulo estadístico (`comun.estadistica`)

`Estadigrafo` acumula los estadígrafos de una columna mientras se leen los registros, sin guardarlos en memoria: conteos de válidos y faltantes, frecuencias absolutas y relativas, moda y, si la columna es numérica, media, desviación estándar, coeficiente de variación, cuartiles y percentiles.

- Los códigos `-9` y el campo vacío se cuentan como faltantes con `Estadigrafo.FALTANTES_TEDS`.
- En la versión concurrente cada Worker usa su propia instancia y el Manager las une con `combinar()`, así que la clase no necesita sincronización.
- `guardarFrecuencias(ruta)` escribe la tabla de frecuencias en CSV para graficarla.
- Las pruebas están en `EstadigrafoTest` y se ejecutan desde la carpeta `ProyectoPA`, igual que las demás.

En TEDS la mayoría de las columnas son códigos de categoría (por ejemplo, `AGE` = 5 es un rango de edad), así que para el análisis conviene usar frecuencias y proporciones; la media de un código no tiene interpretación directa.

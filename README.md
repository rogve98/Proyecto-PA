# Proyecto-PA
En este repositorio se encuentra el desarrollo de proyecto de Programación Avanzada que consiste en el procesamiento concurrente de registros de admisiones a tratamiento por consumo de sustancias mediante Java.

## Cómo ejecutar

Compilar desde la carpeta `ProyectoPA` (o con *Build* en IntelliJ):

```
javac -encoding UTF-8 -d out comun/src/comun/*.java comun/src/comun/estadistica/*.java secuencial/src/secuencial/*.java concurrente/src/concurrente/*.java
```

**Versión secuencial**

```
java -cp out secuencial.Main
java -cp out secuencial.Main archivo.csv "1, 20, 25" "col20 <= 5" [carpetaSalida]
```

**Versión concurrente (Manager-Worker)**

```
java -cp out concurrente.Main
java -cp out concurrente.Main archivo.csv "1, 20, 25" "col20 <= 5" [carpetaSalida] [subarchivos] [virtuales:s/n]
java -cp out concurrente.Main --experimento archivo.csv "1, 20, 25" "col20 <= 5" [carpetaSalida] [repeticiones] [virtuales:s/n]
```

Sin argumentos, el programa pregunta la ruta del CSV, las columnas (`1, 3, 5` o `*`), el criterio (`col1 <= 18`, `col2 = "mexicano"`; Enter = sin filtro) y la carpeta de resultados. Si un dato es inválido, lo vuelve a pedir.

Archivos que genera en la carpeta de resultados:

| Archivo | Contenido |
|---|---|
| `salida_secuencial.csv` / `salida_concurrente.csv` | Registros que cumplen el criterio, con las columnas elegidas |
| `errores_secuencial.log` / `errores_concurrente.log` | Líneas que no se pudieron procesar, con su número de línea en el archivo original y el motivo |
| `*_estadisticas.txt`, `*_frecuencias_por_anio.csv` | Top de sustancias y frecuencias por año (solo si el CSV tiene `SUB1` y `ADMYR`) |
| `rendimiento.csv` | Experimento: secuencial y de n a 6n subarchivos (n = procesadores), con tiempos, líneas por segundo, aceleración y eficiencia |

### Clases de la integración

| Clase | Módulo | Papel |
|---|---|---|
| `Consulta` | comun | Archivo, columnas y criterio del usuario (inmutable, se comparte entre hilos) |
| `ProcesadorArchivo` | comun | Procesa un archivo o fragmento: valida, filtra, selecciona columnas, escribe por lotes y manda errores al log. Lo usan las dos versiones |
| `ResultadoParcial` | comun | Contadores (record `ResultadoProcesamiento`) y estadígrafo de un archivo o fragmento; `combinar()` para el Manager |
| `Consola` | comun | Captura de datos del usuario con validación |
| `Main` | secuencial | Procesa el archivo completo en un hilo y mide el tiempo |
| `Worker` | concurrente | `Callable<ResultadoParcial>`: procesa un fragmento |
| `Manager` | concurrente | Divide, crea el pool (un hilo por subarchivo o hilos virtuales), reparte, combina con `Future.get()` y borra la carpeta temporal |
| `Ejecucion` | concurrente | Resultado y tiempos de una ejecución del Manager |
| `Main` | concurrente | Ejecución normal y experimento de rendimiento |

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

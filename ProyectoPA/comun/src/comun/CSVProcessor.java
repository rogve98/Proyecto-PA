package comun;

import java.io.IOException;
import java.nio.file.Path;

import comun.estadistica.Estadigrafo;

/**
 * Clase encargada de coordinar el procesamiento de un archivo CSV.
 *
 * Integra las operaciones de lectura, validación estructural,
 * filtrado, proyección de columnas, escritura de registros
 * y acumulación estadística.
 *
 * Los registros que no pueden procesarse se registran mediante
 * ErrorLogger, conservando su contenido y numeración original.
 *
 * El procesamiento se realiza de manera progresiva, sin cargar
 * la totalidad del archivo en memoria.
 *
 * Esta clase es reutilizable en las implementaciones secuencial
 * y concurrente. No administra hilos ni divide archivos.
 *
 * Cada ejecución utiliza un lector y contadores independientes.
 * El escritor y el logger pueden compartirse entre múltiples
 * ejecuciones gracias a sus mecanismos de sincronización.
 *
 * @version 1.0
 */
public final class CSVProcessor {

    // Componente encargado de la validación estructural.
    private final CSVValidator validador;

    // Condición de filtrado. Puede ser nula.
    private final CSVFilter filtro;

    // Componente encargado de la proyección de columnas.
    private final ColumnSelector selector;

    // Escritor de los registros aceptados.
    private final CSVWriter escritor;

    // Componente encargado del registro de errores.
    private final ErrorLogger logger;

    /**
     * Inicializa el procesador mediante los componentes
     * necesarios para ejecutar el flujo de procesamiento.
     *
     * Las dependencias se reciben desde el exterior, permitiendo
     * reutilizar componentes y compartir recursos de escritura
     * entre múltiples Workers.
     *
     * @param validador validador estructural de registros.
     * @param filtro condición de filtrado, o null para aceptar
     *               todos los registros estructuralmente válidos.
     * @param selector selector de columnas.
     * @param escritor escritor del archivo CSV resultante.
     * @param logger componente encargado del registro de errores.
     * @throws IllegalArgumentException si alguno de los
     * componentes obligatorios es nulo.
     */
    public CSVProcessor(
            CSVValidator validador,
            CSVFilter filtro,
            ColumnSelector selector,
            CSVWriter escritor,
            ErrorLogger logger) {

        if (validador == null || selector == null
                || escritor == null || logger == null) {

            throw new IllegalArgumentException(
                    "Los componentes obligatorios no pueden ser nulos.");
        }

        this.validador = validador;
        this.filtro = filtro;
        this.selector = selector;
        this.escritor = escritor;
        this.logger = logger;
    }

    /**
     * Procesa los registros de un archivo CSV de manera progresiva.
     *
     * Valida cada registro, evalúa la condición de filtrado,
     * proyecta las columnas seleccionadas y escribe los
     * registros aceptados.
     *
     * Los registros inválidos se registran en el archivo de
     * errores, mientras que aquellos que no satisfacen el
     * filtro se descartan sin considerarse errores.
     *
     * Si se proporciona un estadígrafo, se acumulan las
     * estadísticas de los registros aceptados utilizando
     * sus campos originales.
     *
     * El método administra el ciclo de vida de su propio
     * lector, pero no cierra el escritor ni el logger,
     * ya que estos recursos pueden ser compartidos.
     *
     * Los registros sintácticamente incorrectos se contabilizan
     * como inválidos y se almacenan en el registro de errores,
     * permitiendo continuar con los registros posteriores.
     *
     * @param ruta ruta del archivo CSV que se procesará.
     * @param primeraLineaOriginal número de línea del primer
     *        registro respecto al archivo original.
     * @param estadigrafo acumulador estadístico, o null
     *        para deshabilitar el análisis estadístico.
     * @return resultado con los contadores de registros
     *         procesados, aceptados, descartados e inválidos.
     * @throws IOException si ocurre un error de entrada/salida.
     * @throws IllegalArgumentException si el número de línea
     *         inicial es inválido.
     */
    public ResultadoProcesamiento procesar(
            Path ruta,
            long primeraLineaOriginal,
            Estadigrafo estadigrafo) throws IOException {

        if (primeraLineaOriginal < 2) {
            throw new IllegalArgumentException(
                    "Número de línea inicial inválido.");
        }

        long procesados = 0;
        long aceptados = 0;
        long descartados = 0;
        long invalidos = 0;

        try (CSVReader lector = new CSVReader(ruta)) {

            while (true) {

                String[] registro;

                try {

                    registro = lector.leerRegistro();

                } catch (IllegalArgumentException e) {

                    procesados++;
                    invalidos++;

                    long numeroLinea = primeraLineaOriginal
                            + lector.getNumeroLinea() - 2;

                    logger.registrar(
                            numeroLinea,
                            lector.getUltimaLinea(),
                            "Error sintáctico CSV: " + e.getMessage()
                    );

                    continue;
                }

                if (registro == null) {
                    break;
                }

                procesados++;

                long numeroLinea = primeraLineaOriginal
                        + lector.getNumeroLinea() - 2;

                // 1. Validación estructural.
                if (!validador.esValido(registro)) {

                    logger.registrar(
                            numeroLinea,
                            lector.getUltimaLinea(),
                            "Número de columnas incorrecto."
                    );

                    invalidos++;
                    continue;
                }

                // 2. Evaluación del filtro.
                boolean cumple;

                try {

                    cumple = filtro == null
                            || filtro.cumple(registro);

                } catch (NumberFormatException e) {

                    logger.registrar(
                            numeroLinea,
                            lector.getUltimaLinea(),
                            "Campo numérico inválido."
                    );

                    invalidos++;
                    continue;
                }

                if (!cumple) {

                    descartados++;
                    continue;
                }

                // 3. Proyección de columnas.
                String[] seleccionado =
                        selector.seleccionar(registro);

                // 4. Escritura del registro.
                escritor.escribirRegistro(seleccionado);

                // 5. Acumulación estadística.
                if (estadigrafo != null) {

                    estadigrafo.registrar(registro);
                }

                aceptados++;
            }
        }

        return new ResultadoProcesamiento(
                procesados,
                aceptados,
                descartados,
                invalidos
        );
    }
}
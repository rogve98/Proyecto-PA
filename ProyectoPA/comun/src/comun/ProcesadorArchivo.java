package comun;

import comun.estadistica.Estadigrafo;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Procesa un archivo CSV línea por línea: valida, filtra, selecciona
 * columnas, escribe en la salida y manda al log lo que no se pudo procesar.
 *
 * Es el mismo código para las dos versiones:
 * - la secuencial lo llama una vez con el archivo completo;
 * - en la concurrente, cada Worker lo llama con su fragmento.
 *
 * Es seguro usar la misma instancia desde varios hilos porque:
 * - la Consulta es inmutable;
 * - CSVWriter y ErrorLogger tienen sus métodos sincronizados;
 * - todo lo demás (lector, lote, contadores) son variables locales de procesar().
 *
 * @version 1.0
 */
public class ProcesadorArchivo {

    /** Registros que se acumulan antes de escribirlos juntos. */
    public static final int TAMANO_LOTE = 1_000;

    private final Consulta consulta;
    private final CSVWriter salida;
    private final ErrorLogger errores;

    public ProcesadorArchivo(Consulta consulta, CSVWriter salida, ErrorLogger errores) {
        this.consulta = consulta;
        this.salida = salida;
        this.errores = errores;
    }

    /**
     * Procesa un archivo CSV con encabezado.
     *
     * @param archivo      archivo completo o fragmento.
     * @param primeraLinea número de línea, en el archivo ORIGINAL, del primer
     *                     registro (2 para el archivo completo, porque la línea 1
     *                     es el encabezado). Sirve para que el log indique la
     *                     línea real aunque el error esté en un fragmento.
     * @return contadores y estadísticas de este archivo.
     * @throws IOException si falla la lectura o la escritura.
     */
    public ResultadoParcial procesar(Path archivo, long primeraLinea) throws IOException {
        Estadigrafo estadigrafo = consulta.crearEstadigrafo();
        CSVValidator validador = new CSVValidator(consulta.getNumeroColumnas());
        List<String[]> lote = new ArrayList<>(TAMANO_LOTE);
        long procesados = 0;
        long aceptados = 0;
        long descartados = 0;
        long invalidos = 0;

        try (CSVReader lector = new CSVReader(archivo)) {
            String[] registro;
            while ((registro = lector.leerRegistro()) != null) {
                procesados++;
                // CSVReader cuenta las líneas de ESTE archivo (el encabezado es la 1);
                // se traslada al número de línea del archivo original.
                long numeroLinea = primeraLinea + (lector.getNumeroLinea() - 2);
                try {
                    if (!validador.esValido(registro)) {
                        registrarError(numeroLinea, lector.getUltimaLinea(), String.format(
                                "Se esperaban %d columnas y tiene %d.",
                                consulta.getNumeroColumnas(), registro.length));
                        invalidos++;
                    } else if (consulta.cumple(registro)) {
                        lote.add(consulta.seleccionar(registro));
                        if (estadigrafo != null) {
                            estadigrafo.registrar(registro);
                        }
                        aceptados++;
                        if (lote.size() == TAMANO_LOTE) {
                            escribirLote(lote);
                        }
                    } else {
                        descartados++;
                    }
                } catch (NumberFormatException e) {
                    registrarError(numeroLinea, lector.getUltimaLinea(),
                            "Valor no numérico en la columna del criterio.");
                    invalidos++;
                } catch (IllegalArgumentException e) {
                    registrarError(numeroLinea, lector.getUltimaLinea(), e.getMessage());
                    invalidos++;
                }
            }
            escribirLote(lote);
        }
        return new ResultadoParcial(
                new ResultadoProcesamiento(procesados, aceptados, descartados, invalidos),
                estadigrafo);
    }

    /**
     * Escribe todo el lote con un solo bloqueo del escritor compartido.
     * Los métodos de CSVWriter ya son synchronized; al tomar aquí el mismo
     * monitor, ningún otro hilo puede intercalar líneas dentro del lote y
     * cada hilo bloquea una vez cada 1000 registros en lugar de en cada uno.
     */
    private void escribirLote(List<String[]> lote) throws IOException {
        if (lote.isEmpty()) {
            return;
        }
        synchronized (salida) {
            for (String[] r : lote) {
                salida.escribirRegistro(r);
            }
        }
        lote.clear();
    }

    private void registrarError(long numeroLinea, String linea, String motivo) throws IOException {
        errores.registrar(numeroLinea, linea, motivo);
    }
}

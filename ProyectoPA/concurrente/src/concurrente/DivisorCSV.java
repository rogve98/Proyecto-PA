package concurrente;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.DirectoryStream;
import java.nio.file.StandardOpenOption;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

/**
 * Divide un archivo CSV en fragmentos temporales consecutivos
 * sin cargar el archivo completo en memoria.
 *
 * Conserva los encabezados, registros y numeros de linea
 * originales para su procesamiento concurrente.
 */
public class DivisorCSV {

    private final Set<Path> carpetasTemporales = new HashSet<>();

    /**
     * @return Numero de procesadores disponibles para la JVM.
     */
    public int obtenerNumeroProcesadores() {

        return Runtime.getRuntime().availableProcessors();
    }

    /**
     * Crea una carpeta temporal para almacenar los fragmentos.
     *
     * @return Ruta de la carpeta temporal.
     * @throws IOException Si no se puede crear la carpeta.
     */
    public Path crearCarpetaTemporal() throws IOException {

        Path carpeta = Files.createTempDirectory("teds-partes-");

        carpetasTemporales.add(carpeta);

        return carpeta;
    }

    /**
     * Cuenta los registros sin incluir el encabezado.
     *
     * @param ruta Ruta del archivo CSV.
     * @return Cantidad de registros.
     * @throws IOException Si ocurre un error de lectura.
     */
    public long contarRegistros(Path ruta) throws IOException {

        long contador = 0;

        try (BufferedReader lector = Files.newBufferedReader(
                ruta, StandardCharsets.UTF_8)) {

            String encabezado = lector.readLine();

            if (encabezado == null) {

                throw new IOException("El archivo está vacío.");
            }

            while (lector.readLine() != null) {

                contador++;
            }
        }

        return contador;
    }

    /**
     * Divide el CSV en fragmentos con cantidades equilibradas
     * de registros y conserva el encabezado en cada archivo.
     *
     * @param ruta Ruta del archivo original.
     * @param numeroArchivos Cantidad solicitada de fragmentos.
     * @param carpetaTemporal Carpeta creada por este divisor.
     * @return Lista de fragmentos generados.
     * @throws IOException Si ocurre un error de entrada o salida.
     * @throws IllegalArgumentException Si los argumentos
     *         no son validos.
     */
    public List<FragmentoCSV> dividir(Path ruta,
                              int numeroArchivos,
                              Path carpetaTemporal) throws IOException {

        if (numeroArchivos <= 0) {

            throw new IllegalArgumentException(
                    "El número de archivos debe ser positivo.");
        }

        if (!carpetasTemporales.contains(carpetaTemporal)) {

            throw new IllegalArgumentException(
                    "Carpeta temporal no reconocida.");
        }

        long totalRegistros = contarRegistros(ruta);

        List<FragmentoCSV> partes = new ArrayList<>();

        if (totalRegistros == 0) {

            return partes;
        }

        numeroArchivos = (int) Math.min(
                numeroArchivos, totalRegistros);

        long registrosPorArchivo = totalRegistros / numeroArchivos;
        long sobrantes = totalRegistros % numeroArchivos;

        long primeraLinea = 2;

        try (BufferedReader lector = Files.newBufferedReader(
                ruta, StandardCharsets.UTF_8)) {

            String encabezado = lector.readLine();

            if (encabezado == null) {

                throw new IOException("El archivo está vacío.");
            }

            for (int i = 0; i < numeroArchivos; i++) {

                long cantidad = registrosPorArchivo;

                if (i < sobrantes) {

                    cantidad++;
                }

                Path rutaParte = carpetaTemporal.resolve(
                        "parte_" + (i + 1) + ".csv");

                try (BufferedWriter escritor = Files.newBufferedWriter(
                        rutaParte, StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE_NEW,
                        StandardOpenOption.WRITE)) {

                    escritor.write(encabezado);
                    escritor.newLine();

                    for (long j = 0; j < cantidad; j++) {

                        String linea = lector.readLine();

                        if (linea == null) {

                            throw new IOException(
                                    "Fin inesperado del archivo.");
                        }

                        escritor.write(linea);
                        escritor.newLine();
                    }
                }

                partes.add(new FragmentoCSV(
                        rutaParte, primeraLinea, cantidad));

                primeraLinea += cantidad;
            }

            if (lector.readLine() != null) {

                throw new IOException(
                        "El archivo cambió durante la división.");
            }
        }

        return partes;
    }

    /**
     * Elimina los archivos y la carpeta temporal correspondiente.
     * Solo acepta carpetas creadas por esta instancia.
     *
     * @param carpetaTemporal Carpeta temporal que se eliminara.
     * @throws IOException Si ocurre un error de eliminacion.
     * @throws IllegalArgumentException Si la carpeta no es reconocida.
     */
    public void eliminarTemporales(Path carpetaTemporal)
            throws IOException {

        if (!carpetasTemporales.contains(carpetaTemporal)) {

            throw new IllegalArgumentException(
                    "Carpeta temporal no reconocida.");
        }

        try (DirectoryStream<Path> archivos =
                Files.newDirectoryStream(carpetaTemporal)) {

            for (Path archivo : archivos) {

                Files.deleteIfExists(archivo);
            }
        }

        Files.deleteIfExists(carpetaTemporal);

        carpetasTemporales.remove(carpetaTemporal);
    }
}
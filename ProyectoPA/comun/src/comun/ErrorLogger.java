package comun;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/**
 * Registra las lineas que no pudieron procesarse
 * y el motivo de cada error.
 * Permite el acceso sincronizado desde varios hilos
 * que comparten la misma instancia.
 */
public class ErrorLogger implements AutoCloseable {

    private final BufferedWriter escritor;

    /**
     * Crea un archivo de errores con codificacion UTF-8.
     * Si el archivo ya existe, se sobrescribe.
     *
     * @param ruta Ruta del archivo de errores.
     * @throws IOException Si no se puede abrir el archivo.
     */
    public ErrorLogger(Path ruta) throws IOException {
        escritor = Files.newBufferedWriter(
                ruta, StandardCharsets.UTF_8);
    }

    /**
     * Registra una linea que no pudo procesarse.
     * La sincronizacion evita que se mezclen los
     * mensajes de error de diferentes hilos.
     *
     * @param numeroLinea Numero de la linea original.
     * @param linea Contenido de la linea.
     * @param motivo Descripcion del error.
     * @throws IOException Si ocurre un error de escritura.
     */
    public synchronized void registrar(long numeroLinea,
                                       String linea,
                                       String motivo) throws IOException {

        escritor.write("Linea: " + numeroLinea);
        escritor.newLine();

        escritor.write("Registro: " + linea);
        escritor.newLine();

        escritor.write("Motivo: " + motivo);
        escritor.newLine();

        escritor.write("----------------------------------------");
        escritor.newLine();
    }

    /**
     * Cierra el archivo de errores y libera los recursos.
     *
     * @throws IOException Si ocurre un error durante el cierre.
     */
    @Override
    public synchronized void close() throws IOException {
        escritor.close();
    }
}
package comun;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/**
 *Clase encargada de la lectura secuencial de archivos CSV
 *
 * Permite procesar archivos de gran tamaño mediante una lectura
 * progresiva de sus registros, sin almacenar la totalidad del
 * archivo en memoria.
 *
 * Sus principales responsabilidades son:
 * - Abrir el arcivo utilizando BufferReader.
 * - Identificar y almacenar el encabezado.
 * - Separar los campos de cada registro.
 * - Proporcionar acceso a la información del encabezado.
 * - Gestionar el cierre de los recursos de lectura.
 *
 * Esta clase es reutilizable en las implementaciones secuencial
 * y concurrente del proyecto. Cada instancia mantiene un lector
 * independiente y no debe compartirse entre múltiples hilos.
 *
 * Actualmente admito archivos CSV simples, delimitados por comas,
 * sin campos entrecomillados que contengan comas o saltos de línea.
 *
 * @author Rodrigo Vega
 * @version 1.1
 */

public class CSVReader implements AutoCloseable {

    // Lector asociado al archivo CSV
    private final BufferedReader lector;

    // Arreglo con los nombres de las columnas del archivo
    private final String[] encabezado;

    // Número de la última línea leída, incluyendo el encabezado.
    private long numeroLinea = 1;

    // Contenido original del último registro leído.
    private String ultimaLinea;

    /**
     * Abre un archivo CSV y obtiene su encabezado.
     *
     * Al finalizar la construcción, el lector queda posicionado
     * en el primer registro posterior al encabezado.
     *
     * @param ruta ruta del archivo CSV.
     * @throws IOException si el archivo está vacío o se produce
     *                      un error de entrado/salida.
     */
    public CSVReader(Path ruta) throws IOException{

        lector = Files.newBufferedReader(
                ruta, StandardCharsets.UTF_8);

        try {
            String primeraLinea = lector.readLine();

            if (primeraLinea == null){
                throw new IOException("El archivo esta vacío.");
            }

            encabezado = CSVParser.parsear(primeraLinea);

        } catch (IOException | RuntimeException e){

            try {
                lector.close();
            } catch (IOException cierre){
                e.addSuppressed(cierre);
            }

            throw e;
        }
    }

    /**
     * Obtiene los nombres de las columnas del archivo.
     *
     * Devuelve una copia del arreglo para proteger el estado
     * interno del objeto.
     *
     * @return copia del encabezado del CSV.
     */
    public String[] getEncabezado(){
        return encabezado.clone();
    }

    /**
     * Obtiene el número de columnas definido por el encabezado.
     *
     * @return cantidad de columnas del archivo.
     */
    public int getNumeroColumnas(){
        return encabezado.length;
    }

    /**
     * Lee el siguiente registro del archivo y separa sus campos.
     *
     * Conserva los campos vacíos, incluyendo aquellos ubicados
     * al final del registro.
     *
     * Cada invocación avanza una línea en el archivo.
     *
     * Delega la interpretación sintáctica del registro
     * a CSVParser.
     *
     * @throws IllegalArgumentException si el registro
     *         presenta una estructura CSV incorrecta.
     *
     * @return arreglo con los campos del registro, o null
     * si se alcanza el final del archivo.
     * @throws IOException si ocurre un error durante la lectura.
     */
    public String[] leerRegistro() throws IOException {

        String linea = lector.readLine();

        if (linea == null){
            return null;
        }

        numeroLinea++;
        ultimaLinea = linea;
        return CSVParser.parsear(linea);
    }

    /**
     * Obtiene el número de la última línea leída,
     * incluyendo el encabezado en la numeración.
     *
     * @return número de línea dentro del archivo.
     */
    public long getNumeroLinea() {
        return numeroLinea;
    }

    /**
     * Obtiene el contenido original del último registro leído.
     *
     * @return última línea leída, o null si todavía
     * no se ha leído ningún registro.
     */
    public String getUltimaLinea() {
        return ultimaLinea;
    }

    /**
     * Cierra el lector y libera recursos asociados al archivo.
     *
     * Este método se invoca automáticamente cuando la instancia
     * se utiliza dentro de un bloque try-with-resorces.
     *
     * @throws IOException si ocurre un error durante el cierre.
     */
    @Override
    public void close() throws  IOException {
        lector.close();
    }
}

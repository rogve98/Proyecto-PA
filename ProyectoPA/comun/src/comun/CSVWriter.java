package comun;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/**
 * Permite escribir encabezados y registros en un archivo CSV.
 * Utiliza escritura con buffer y permite el acceso sincronizado
 * desde varios hilos que comparten la misma instancia.
 */
public class CSVWriter implements AutoCloseable {

    private final BufferedWriter escritor;

    /**
     * Crea un escritor CSV con codificacion UTF-8.
     * Si el archivo ya existe, se sobrescribe.
     *
     * @param ruta Ruta del archivo de salida.
     * @throws IOException Si no se puede abrir el archivo.
     */
    public CSVWriter(Path ruta) throws IOException {
        escritor = Files.newBufferedWriter(
                ruta, StandardCharsets.UTF_8);
    }

    /**
     * Escribe el encabezado del archivo CSV.
     *
     * @param encabezado Nombres de las columnas.
     * @throws IOException Si ocurre un error de escritura.
     */
    public void escribirEncabezado(String[] encabezado) throws IOException {
        escribirRegistro(encabezado);
    }

    /**
     * Escribe un registro separado por comas.
     * La sincronizacion evita que se mezclen registros
     * escritos por diferentes hilos.
     *
     * @param registro Valores de las columnas.
     * @throws IOException Si ocurre un error de escritura.
     */
	


   public synchronized void escribirRegistro(String[] registro)
           throws IOException {

       StringBuilder linea = new StringBuilder();

       for (int i = 0; i < registro.length; i++) {

           if (i > 0) {

               linea.append(',');
           }

           linea.append(escaparCampo(String.valueOf(registro[i])));
       }

       escritor.write(linea.toString());
       escritor.newLine();
   }

   /**
    * Escapa los caracteres especiales de un campo CSV.
    */
   private String escaparCampo(String campo) {

       if (campo.indexOf(',') >= 0
               || campo.indexOf('"') >= 0
               || campo.indexOf('\r') >= 0
               || campo.indexOf('\n') >= 0) {

           return "\"" + campo.replace("\"", "\"\"") + "\"";
       }

       return campo;
   }


    
    /**
     * Cierra el escritor y libera los recursos utilizados.
     *
     * @throws IOException Si ocurre un error durante el cierre.
     */
    @Override
    public synchronized void close() throws IOException {
        escritor.close();
    }
}
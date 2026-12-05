package secuencial;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileSystemException;

import comun.CSVReader;
import comun.CSVValidator;
import java.util.Arrays;

/**
 * Clase principal del método secuencial.
 *
 * Funciona como punto de partida de entrada de la aplicación y coordina
 * la ejecución del procesamiento secuencial del archivo CSV,
 * delegando las operaciones de lectura a la clase CSVReader
 * del módulo comun.
 *
 * Sus responsabilidad actuales son:
 * - Establecer la ruta del archivo de entrada.
 * - Inicializar una instancia de CSVReader.
 * - Consultar el encabezado y el número de columnas.
 * - Recorrer secuencialmente los registros del archivo.
 * - Gestionar las excepciones durante la ejecución
 * - Presentar los resultados en la consola.
 *
 * En esta etapa, la clase permite validar el funcionamiento
 * de CSVReader antes de incorporar las operaciones de filtrado,
 * selección de columnas y análisis estadístico.
 *
 * @author Rodrigo Vega
 * @version 1.1
 */

public class Main {

  /**
   * Punto de entrada de la implementación secuencial.
   *
   * Coordina la lectura del archivo CSV, contabiliza sus registros
   * y gestiona las excepciones que puedan producirse.
   *
   * @param args argumentos de línea de comandos.
   *             Actualmente no se utilizan.
   */
  public static void main(String[] args){

    Path ruta;

    try {
      ruta = Path.of("../data/teds_test.csv");
    } catch (InvalidPathException e) {
      System.err.println("Ruta inválida: " + e.getInput());
      return;
    }

    long contador = 0;

    try (CSVReader lector = new CSVReader(ruta)){

      // Información del encabezado
      System.out.println(Arrays.toString(lector.getEncabezado()));

      // Inicializador del validador
      CSVValidator validador = new CSVValidator(lector.getNumeroColumnas());

      long validos = 0;
      long invalidos = 0;

      String[] registro;

      while ((registro = lector.leerRegistro()) != null) {

        if (validador.esValido(registro)){
          validos++;
        } else {
          invalidos++;
        }
      }

      System.out.println("Registros válidos: " + validos);
      System.out.println("Registros inválidos: " + invalidos);
      System.out.println("Total: " + (validos + invalidos));
    }
    catch (NoSuchFileException e) {
      System.err.println("El archivo no existe: " + e.getFile());
    } catch (AccessDeniedException e) {
      System.err.println("Acceso denegado: " + e.getMessage());
    } catch (FileSystemException e) {
      System.err.println("Error del sistema de archivos: " + e.getMessage());
    } catch (IOException e){
      System.err.println("Error de entrada/salida: " + e.getMessage());
    } catch (SecurityException e){
      System.err.println("Error de seguridad: " + e.getMessage());
    }
  }
}
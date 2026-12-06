package secuencial;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileSystemException;
import java.util.Scanner;

import comun.Consola;
import comun.Consulta;

/**
 * Clase principal de la implementación secuencial.
 *
 * Funciona como punto de entrada de la aplicación y coordina
 * la configuración necesaria para el procesamiento secuencial
 * de archivos CSV.
 *
 * Delega la interacción con el usuario a la clase Consola
 * y la configuración de los parámetros de procesamiento
 * a la clase Consulta, ambas pertenecientes al módulo comun.
 *
 * Sus responsabilidades actuales son:
 * - Solicitar el archivo CSV de entrada.
 * - Obtener las columnas de interés y el criterio de filtrado.
 * - Determinar la carpeta de salida.
 * - Presentar los parámetros de procesamiento.
 * - Gestionar las excepciones que impiden continuar la ejecución.
 *
 * En esta etapa se valida la configuración de la aplicación
 * antes de incorporar el procesamiento de registros y la
 * medición del rendimiento.
 *
 * @author Rodrigo Vega
 * @version 1.2
 */
public class Main {

  /**
   * Punto de entrada de la implementación secuencial.
   *
   * Inicializa la interacción con el usuario, obtiene los
   * parámetros necesarios para configurar el procesamiento
   * y gestiona las excepciones producidas durante esta etapa.
   *
   * Utiliza try-with-resources para garantizar el cierre
   * del Scanner al finalizar la ejecución.
   *
   * @param args argumentos de línea de comandos.
   *             Actualmente no se utilizan.
   */
  public static void main(String[] args) {

    System.out.println(
            "=== PROCESADOR CSV SECUENCIAL ===");

    try (Scanner scanner = new Scanner(System.in)) {

      Consola consola = new Consola(scanner);

      Path archivo = consola.pedirArchivo();

      Consulta consulta = consola.pedirConsulta(archivo);

      Path carpeta = consola.pedirCarpetaSalida(archivo);

      System.out.println("\n=== CONFIGURACIÓN ===");

      System.out.println("Archivo: "
              + consulta.getArchivo());

      System.out.println("Columnas: "
              + consulta.getTextoColumnas());

      System.out.println("Criterio: "
              + consulta.getTextoCriterio());

      System.out.println("Carpeta de salida: "
              + carpeta.toAbsolutePath());

    } catch (InvalidPathException e) {

      System.err.println(
              "Ruta inválida: " + e.getInput());

    } catch (NoSuchFileException e) {

      System.err.println(
              "El archivo no existe: " + e.getFile());

    } catch (AccessDeniedException e) {

      System.err.println(
              "Acceso denegado: " + e.getMessage());

    } catch (FileSystemException e) {

      System.err.println(
              "Error del sistema de archivos: "
                      + e.getMessage());

    } catch (IOException e) {

      System.err.println(
              "Error de entrada/salida: "
                      + e.getMessage());

    } catch (IllegalArgumentException e) {

      System.err.println(
              "Error de configuración: "
                      + e.getMessage());

    } catch (IllegalStateException e) {

      System.err.println(
              "Error de ejecución: "
                      + e.getMessage());

    } catch (SecurityException e) {

      System.err.println(
              "Error de seguridad: "
                      + e.getMessage());
    }
  }
}
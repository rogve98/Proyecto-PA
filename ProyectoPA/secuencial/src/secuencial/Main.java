package secuencial;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileSystemException;
import java.util.Scanner;
import java.nio.file.Files;


import comun.Consola;
import comun.Consulta;
import comun.CSVValidator;
import comun.CSVWriter;
import comun.ErrorLogger;
import comun.CSVProcessor;
import comun.ResultadoProcesamiento;
import comun.MedidorRendimiento;
import comun.estadistica.Estadigrafo;

/**
 * Clase principal de la implementación secuencial.
 *
 * Funciona como punto de entrada de la aplicación y coordina
 * el procesamiento secuencial de archivos CSV mediante los
 * componentes especializados del módulo comun.
 *
 * Sus responsabilidades son:
 * <ul>
 *   <li>Obtener y validar los parámetros de procesamiento.</li>
 *   <li>Configurar los componentes necesarios.</li>
 *   <li>Proteger el archivo original contra sobrescrituras.</li>
 *   <li>Coordinar la ejecución del procesamiento secuencial.</li>
 *   <li>Administrar los recursos de escritura.</li>
 *   <li>Medir el tiempo de ejecución y el rendimiento.</li>
 *   <li>Presentar y almacenar los resultados.</li>
 *   <li>Gestionar las excepciones de la aplicación.</li>
 * </ul>
 *
 * Delega la lectura, validación, filtrado, proyección de
 * columnas y acumulación estadística a CSVProcessor.
 *
 * El procesamiento se realiza en un solo hilo, sin cargar
 * la totalidad del archivo en memoria.
 *
 * La aplicación admite dos modalidades de ejecución:
 * <ul>
 *   <li>Interactiva: solicita los parámetros mediante Consola.</li>
 *   <li>Automatizada: recibe los parámetros mediante argumentos
 *       de línea de comandos.</li>
 * </ul>
 *
 * Ambas modalidades utilizan el mismo motor de procesamiento
 * y el mismo procedimiento de medición de rendimiento.
 *
 * La aplicación termina con código de salida 0 cuando la
 * ejecución es satisfactoria y con código 1 cuando se produce
 * una excepción gestionada.
 *
 * @author Rodrigo Vega
 * @version 2.0
 */
public class Main {

  /**
   * Punto de entrada de la implementación secuencial.
   *
   * Determina la modalidad de ejecución según la cantidad
   * de argumentos recibidos y delega el procesamiento al
   * método correspondiente.
   *
   * Gestiona las excepciones que impiden continuar la
   * ejecución y establece el código de salida del programa.
   *
   * @param args argumentos de línea de comandos.
   *             Sin argumentos se utiliza el modo interactivo.
   *             Con cinco argumentos se utiliza el modo
   *             automatizado, en el siguiente orden:
   *             entrada, salida, log, columnas y criterio.
   */
  public static void main(String[] args) {

    System.out.println(
            "=== PROCESADOR CSV SECUENCIAL ===");

    try {

      if (args.length == 0) {

        ejecutarInteractivo();

      } else if (args.length == 5) {

        ejecutarArgumentos(args);

      } else {

        throw new IllegalArgumentException(
                "Uso: entrada salida log columnas criterio");
      }

      return;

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

    System.exit(1);
  }

  /**
   * Coordina el procesamiento secuencial de un archivo CSV
   * a partir de una consulta previamente configurada.
   *
   * Determina las rutas de salida, inicializa los componentes,
   * valida las rutas y administra el ciclo de vida del escritor
   * y del registro de errores mediante try-with-resources.
   *
   * Delega el procesamiento de registros a CSVProcessor
   * y mide el tiempo de ejecución mediante MedidorRendimiento.
   *
   * La medición comprende el tiempo integral de procesamiento,
   * incluyendo la determinación y validación de rutas,
   * la inicialización de componentes, la apertura de recursos,
   * el procesamiento de registros y el cierre de los recursos.
   *
   * Excluye la interacción con el usuario, la interpretación
   * de la consulta, la presentación de resultados y la
   * exportación de estadísticas.
   *
   * Si el archivo contiene las columnas SUB1 y ADMYR,
   * presenta y almacena las estadísticas correspondientes
   * al conjunto de datos TEDS.
   *
   * @param consulta configuración del procesamiento.
   * @param salida ruta del archivo CSV de salida.
   * @param log ruta del archivo de registro de errores.
   * @throws IOException si ocurre un error de entrada/salida.
   * @throws IllegalArgumentException si la configuración
   *         o las rutas de los archivos son incompatibles.
   * @throws SecurityException si existen restricciones
   *         de acceso a los recursos.
   */
  private static void ejecutar(
          Consulta consulta,
          Path salida,
          Path log) throws IOException {

    System.out.println("\nProcesando archivo...");

    // 1. Iniciar la medición.
    long inicio = MedidorRendimiento.iniciar();

    // 2. Determinar las rutas de los archivos.
    Path entrada = consulta.getArchivo();

    Path frecuencias = salida.resolveSibling(
            salida.getFileName().toString()
                    + ".frecuencias.csv");

    // 3. Validar las rutas.
    validarRutas(entrada, salida, log, frecuencias);

    // 4. Configurar los componentes.
    CSVValidator validador = new CSVValidator(
            consulta.getNumeroColumnas());

    Estadigrafo estadigrafo =
            consulta.crearEstadigrafo();

    ResultadoProcesamiento resultado;

    // 5. Abrir los recursos de escritura.
    try (CSVWriter escritor = new CSVWriter(salida);
         ErrorLogger logger = new ErrorLogger(log)) {

      escritor.escribirEncabezado(
              consulta.getEncabezadoSalida());

      CSVProcessor procesador = new CSVProcessor(
              validador,
              consulta.getFiltro(),
              consulta.getSelector(),
              escritor,
              logger
      );

      // 6. Ejecutar el procesamiento secuencial.
      resultado = procesador.procesar(
              entrada,
              2,
              estadigrafo
      );
    }

    // 7. Finalizar la medición.
    double segundos =
            MedidorRendimiento.segundosTranscurridos(inicio);

    // 8. Presentar los resultados.
    mostrarResultados(resultado, segundos);

    System.out.println("\nArchivo de salida: "
            + salida.toAbsolutePath());

    System.out.println("Archivo de errores: "
            + log.toAbsolutePath());

    // 9. Presentar y guardar las estadísticas.
    if (estadigrafo != null) {

      System.out.println(estadigrafo.reporte());

      estadigrafo.guardarFrecuenciasPorAnio(frecuencias);

      System.out.println("Archivo de frecuencias: "
              + frecuencias.toAbsolutePath());
    }
  }

  /**
   * Comprueba que las rutas proporcionadas correspondan
   * a archivos diferentes.
   *
   * Realiza comparaciones por pares para evitar que los
   * archivos de salida sobrescriban el archivo original
   * o interfieran entre sí.
   *
   * Para k rutas, realiza como máximo k(k-1)/2 comparaciones,
   * por lo que su complejidad en número de comparaciones
   * es cuadrática en el peor caso.
   *
   * @param rutas conjunto de rutas que deben verificarse.
   * @throws IOException si ocurre un error al consultar
   *         el sistema de archivos.
   * @throws IllegalArgumentException si dos rutas
   *         corresponden al mismo archivo.
   */
  private static void validarRutas(
          Path... rutas) throws IOException {

    for (int i = 0; i < rutas.length; i++) {

      for (int j = i + 1; j < rutas.length; j++) {

        if (mismaRuta(rutas[i], rutas[j])) {

          throw new IllegalArgumentException(
                  "Las rutas deben ser diferentes: "
                          + rutas[i] + " y " + rutas[j]);
        }
      }
    }
  }

  /**
   * Determina si dos rutas hacen referencia al mismo archivo.
   *
   * Compara inicialmente sus representaciones absolutas
   * y normalizadas. Si ambas rutas existen, utiliza
   * Files.isSameFile para comprobar su identidad
   * en el sistema de archivos.
   *
   * @param primera primera ruta que se comparará.
   * @param segunda segunda ruta que se comparará.
   * @return true si ambas rutas corresponden al mismo
   *         archivo; false en caso contrario.
   * @throws IOException si ocurre un error durante
   *         la comprobación de los archivos.
   */
  private static boolean mismaRuta(
          Path primera,
          Path segunda) throws IOException {

    Path p1 = primera.toAbsolutePath().normalize();
    Path p2 = segunda.toAbsolutePath().normalize();

    if (p1.equals(p2)) {
      return true;
    }

    return Files.exists(p1)
            && Files.exists(p2)
            && Files.isSameFile(p1, p2);
  }

  /**
   * Presenta los resultados del procesamiento secuencial
   * y sus métricas de rendimiento.
   *
   * Muestra la cantidad de registros procesados, aceptados,
   * descartados e inválidos, así como el tiempo de ejecución
   * y la tasa de procesamiento.
   *
   * El rendimiento se calcula dividiendo la cantidad total
   * de registros procesados entre el tiempo transcurrido
   * en segundos.
   *
   * @param resultado contadores obtenidos del procesamiento.
   * @param segundos tiempo de ejecución expresado en segundos.
   * @throws IllegalArgumentException si el tiempo no es
   *         positivo y finito o los datos son inválidos.
   */
  private static void mostrarResultados(
          ResultadoProcesamiento resultado,
          double segundos) {

    double rendimiento =
            MedidorRendimiento.lineasPorSegundo(
                    resultado.procesados(),
                    segundos
            );

    System.out.println("\n=== RESULTADOS ===");

    System.out.println("Registros procesados: "
            + resultado.procesados());

    System.out.println("Registros aceptados: "
            + resultado.aceptados());

    System.out.println("Registros descartados: "
            + resultado.descartados());

    System.out.println("Registros inválidos: "
            + resultado.invalidos());

    System.out.printf(
            "Tiempo total: %.6f segundos%n",
            segundos);

    System.out.printf(
            "Registros por segundo: %.2f%n",
            rendimiento);
  }

  /**
   * Ejecuta la aplicación en modalidad interactiva.
   *
   * Solicita al usuario el archivo de entrada, las columnas
   * de interés, el criterio de filtrado y el directorio
   * donde se almacenarán los resultados.
   *
   * Construye la consulta y las rutas de salida antes de
   * delegar el procesamiento al método ejecutar.
   *
   * Administra el Scanner mediante try-with-resources.
   *
   * @throws IOException si ocurre un error de entrada/salida.
   * @throws IllegalArgumentException si la configuración
   *         proporcionada es inválida.
   * @throws IllegalStateException si se interrumpe la entrada
   *         de datos del usuario.
   */
  private static void ejecutarInteractivo()
          throws IOException {

    try (Scanner scanner = new Scanner(System.in)) {

      Consola consola = new Consola(scanner);

      Path archivo = consola.pedirArchivo();

      Consulta consulta =
              consola.pedirConsulta(archivo);

      Path carpeta =
              consola.pedirCarpetaSalida(archivo);

      Path salida = carpeta.resolve(
              "salida_secuencial.csv");

      Path log = carpeta.resolve(
              "errores_secuencial.log");

      System.out.println("\n=== CONFIGURACIÓN ===");

      System.out.println("Archivo: "
              + consulta.getArchivo());

      System.out.println("Columnas: "
              + consulta.getTextoColumnas());

      System.out.println("Criterio: "
              + consulta.getTextoCriterio());

      System.out.println("Carpeta de salida: "
              + carpeta.toAbsolutePath());

      ejecutar(consulta, salida, log);
    }
  }

  /**
   * Ejecuta la aplicación en modalidad automatizada.
   *
   * Interpreta los argumentos de línea de comandos,
   * construye las rutas de los archivos y configura
   * la consulta de procesamiento.
   *
   * Esta modalidad permite realizar experimentos repetidos
   * sin requerir la intervención del usuario.
   *
   * @param args arreglo de cinco argumentos:
   *             entrada, salida, log, columnas y criterio.
   * @throws IOException si ocurre un error de entrada/salida.
   * @throws IllegalArgumentException si las rutas, columnas
   *         o el criterio de filtrado son inválidos.
   */
  private static void ejecutarArgumentos(
          String[] args) throws IOException {

    Path entrada = Path.of(args[0]);
    Path salida = Path.of(args[1]);
    Path log = Path.of(args[2]);

    String columnas = args[3];
    String criterio = args[4];

    Consulta consulta = Consulta.crear(
            entrada,
            columnas,
            criterio
    );

    ejecutar(consulta, salida, log);
  }
}
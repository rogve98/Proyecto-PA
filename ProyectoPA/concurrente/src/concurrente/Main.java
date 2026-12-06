package concurrente;

import comun.CSVWriter;
import comun.Consola;
import comun.Consulta;
import comun.ErrorLogger;
import comun.MedidorRendimiento;
import comun.ProcesadorArchivo;
import comun.ResultadoParcial;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Versión concurrente con el patrón Manager-Worker.
 *
 * Uso interactivo (pregunta todo):
 *     java -cp out concurrente.Main
 *
 * Uso con argumentos (para pruebas y mediciones):
 *     java -cp out concurrente.Main archivo.csv "1, 3, 5" "col1 <= 18" [carpeta] [subarchivos] [virtuales:s/n]
 *     java -cp out concurrente.Main --experimento archivo.csv "1, 3, 5" "col1 <= 18" [carpeta] [repeticiones] [virtuales:s/n]
 *
 * Genera en la carpeta de salida:
 * - salida_concurrente.csv, errores_concurrente.log
 * - concurrente_estadisticas.txt y concurrente_frecuencias_por_anio.csv (solo si es TEDS)
 * - rendimiento.csv, si se ejecuta el experimento de n a 6n subarchivos
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== Procesamiento CONCURRENTE de CSV (Manager-Worker) ===");
        int procesadores = Runtime.getRuntime().availableProcessors();
        System.out.println("Procesadores disponibles: " + procesadores);

        try {
            if (args.length >= 4 && args[0].equals("--experimento")) {
                Path archivo = Path.of(args[1]);
                Consulta consulta = Consulta.crear(archivo, args[2], args[3]);
                Path carpeta = args.length >= 5 ? Path.of(args[4]) : archivo.toAbsolutePath().getParent();
                int repeticiones = args.length >= 6 ? Integer.parseInt(args[5]) : 1;
                boolean virtuales = args.length >= 7 && args[6].equalsIgnoreCase("s");
                experimento(consulta, carpeta, repeticiones, virtuales);

            } else if (args.length >= 2) {
                Path archivo = Path.of(args[0]);
                Consulta consulta = Consulta.crear(archivo, args[1], args.length >= 3 ? args[2] : "");
                Path carpeta = args.length >= 4 ? Path.of(args[3]) : archivo.toAbsolutePath().getParent();
                int subarchivos = args.length >= 5 ? Integer.parseInt(args[4]) : procesadores;
                boolean virtuales = args.length >= 6 && args[5].equalsIgnoreCase("s");
                ejecutar(consulta, carpeta, subarchivos, virtuales);

            } else {
                Consola consola = new Consola(new Scanner(System.in));
                Path archivo = consola.pedirArchivo();
                Consulta consulta = consola.pedirConsulta(archivo);
                Path carpeta = consola.pedirCarpetaSalida(archivo);
                int subarchivos = consola.pedirEntero("Número de subarchivos", procesadores, 1, 10_000);
                boolean virtuales = consola.pedirSiNo("¿Usar hilos virtuales?", false);
                ejecutar(consulta, carpeta, subarchivos, virtuales);

                if (consola.pedirSiNo("\n¿Ejecutar el experimento de rendimiento "
                        + "(secuencial y de " + procesadores + " a " + 6 * procesadores
                        + " subarchivos)?", false)) {
                    int repeticiones = consola.pedirEntero("Repeticiones por configuración", 1, 1, 20);
                    boolean conVirtuales = consola.pedirSiNo("¿Incluir hilos virtuales en el experimento?", false);
                    experimento(consulta, carpeta, repeticiones, conVirtuales);
                }
            }

        } catch (NoSuchFileException e) {
            System.err.println("El archivo no existe: " + e.getFile());
        } catch (AccessDeniedException e) {
            System.err.println("Acceso denegado: " + e.getMessage());
        } catch (FileSystemException e) {
            System.err.println("Error del sistema de archivos: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error de entrada/salida: " + e.getMessage());
        } catch (InvalidPathException e) {
            System.err.println("Ruta inválida: " + e.getInput());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("El procesamiento fue interrumpido.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Error: " + e.getMessage());
        } catch (SecurityException e) {
            System.err.println("Error de seguridad: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------- ejecución

    /** Una ejecución completa con el número de subarchivos indicado. */
    static void ejecutar(Consulta consulta, Path carpeta, int subarchivos, boolean virtuales)
            throws IOException, InterruptedException {
        Path salida = carpeta.resolve("salida_concurrente.csv");
        Path log = carpeta.resolve("errores_concurrente.log");

        System.out.println("\nArchivo:     " + consulta.getArchivo());
        System.out.println("Columnas:    " + consulta.getTextoColumnas());
        System.out.println("Criterio:    " + consulta.getTextoCriterio());
        System.out.println("Subarchivos: " + subarchivos
                + (virtuales ? " (hilos virtuales)" : " (un hilo por subarchivo)"));
        System.out.println("Procesando...\n");

        Ejecucion ejecucion = new Manager(consulta, subarchivos, virtuales).ejecutar(salida, log);
        ResultadoParcial resultado = ejecucion.getResultado();

        System.out.print(resultado.resumen(ejecucion.getSegundosTotales()));
        System.out.printf("  (división del archivo: %.3f s)%n", ejecucion.getSegundosDivision());
        if (ejecucion.getFragmentosFallidos() > 0) {
            System.out.println("Fragmentos que fallaron: " + ejecucion.getFragmentosFallidos()
                    + " (ver el log)");
        }
        System.out.println("\nSalida:  " + salida.toAbsolutePath());
        System.out.println("Errores: " + log.toAbsolutePath());

        if (resultado.guardarEstadisticas(carpeta, "concurrente")) {
            System.out.println("Estadísticas: " + carpeta.resolve("concurrente_estadisticas.txt").toAbsolutePath());
            System.out.println();
            System.out.print(resultado.getEstadigrafo().reporte());
        } else {
            System.out.println("El archivo no tiene las columnas SUB1 y ADMYR: se omiten las estadísticas de sustancias.");
        }
    }

    // ----------------------------------------------------------- experimento

    /**
     * Experimento del punto 6.1 del enunciado: mide la versión secuencial y la
     * concurrente con n, 2n, ..., 6n subarchivos (n = procesadores) y guarda
     * los promedios en rendimiento.csv para graficarlos.
     */
    static void experimento(Consulta consulta, Path carpeta, int repeticiones, boolean conVirtuales)
            throws IOException, InterruptedException {
        int n = Runtime.getRuntime().availableProcessors();
        Path salida = carpeta.resolve("experimento_salida.csv");
        Path log = carpeta.resolve("experimento_errores.log");

        System.out.println("\n=== Experimento de rendimiento ===");
        System.out.println("Calentamiento (lectura previa del archivo, no se mide)...");
        procesarSecuencial(consulta, salida, log);

        List<String[]> filas = new ArrayList<>();
        double secuencial = 0;
        long lineas = 0;
        for (int r = 0; r < repeticiones; r++) {
            long inicio = MedidorRendimiento.iniciar();
            ResultadoParcial res = procesarSecuencial(consulta, salida, log);
            secuencial += MedidorRendimiento.segundosTranscurridos(inicio);
            lineas = res.getContadores().procesados();
        }
        secuencial /= repeticiones;
        System.out.printf("%n%-12s %11s %6s %12s %12s %15s %10s %10s%n",
                "Modo", "Subarchivos", "Hilos", "División s", "Total s", "Líneas/s", "Acelerac.", "Efic. %");
        agregarFila(filas, "secuencial", 1, 1, 0, secuencial, lineas, secuencial);

        for (int k = 1; k <= 6; k++) {
            medirConcurrente(filas, consulta, salida, log, k * n, false, repeticiones, lineas, secuencial);
        }
        if (conVirtuales) {
            for (int k = 1; k <= 6; k++) {
                medirConcurrente(filas, consulta, salida, log, k * n, true, repeticiones, lineas, secuencial);
            }
        }

        Path csv = carpeta.resolve("rendimiento.csv");
        try (CSVWriter escritor = new CSVWriter(csv)) {
            escritor.escribirEncabezado(new String[]{"modo", "subarchivos", "hilos",
                    "segundos_division", "segundos_total", "lineas_por_segundo",
                    "aceleracion", "eficiencia_pct"});
            for (String[] fila : filas) {
                escritor.escribirRegistro(fila);
            }
        }
        Files.deleteIfExists(salida);
        Files.deleteIfExists(log);
        System.out.println("\nResultados del experimento: " + csv.toAbsolutePath());
    }

    private static void medirConcurrente(List<String[]> filas, Consulta consulta, Path salida, Path log,
                                         int subarchivos, boolean virtuales, int repeticiones,
                                         long lineas, double secuencial)
            throws IOException, InterruptedException {
        double division = 0;
        double total = 0;
        int hilos = 0;
        for (int r = 0; r < repeticiones; r++) {
            Ejecucion e = new Manager(consulta, subarchivos, virtuales).ejecutar(salida, log);
            division += e.getSegundosDivision();
            total += e.getSegundosTotales();
            hilos = e.getHilos();
        }
        agregarFila(filas, virtuales ? "virtuales" : "hilos", subarchivos, hilos,
                division / repeticiones, total / repeticiones, lineas, secuencial);
    }

    private static void agregarFila(List<String[]> filas, String modo, int subarchivos, int hilos,
                                    double division, double total, long lineas, double secuencial) {
        double lps = MedidorRendimiento.lineasPorSegundo(lineas, total);
        double aceleracion = MedidorRendimiento.aceleracion(secuencial, total);
        // Para hilos virtuales no hay un número fijo de hilos: la eficiencia se calcula por subarchivo.
        double eficiencia = MedidorRendimiento.eficiencia(secuencial, total,
                hilos > 0 ? hilos : subarchivos);
        System.out.printf("%-12s %11d %6s %12.3f %12.3f %,15.0f %10.2f %10.1f%n",
                modo, subarchivos, hilos > 0 ? String.valueOf(hilos) : "virt.",
                division, total, lps, aceleracion, eficiencia);
        // Locale.ROOT: punto decimal siempre, para que el CSV no se rompa
        // en equipos configurados en español (que usan coma decimal).
        filas.add(new String[]{modo, String.valueOf(subarchivos), String.valueOf(hilos),
                String.format(Locale.ROOT, "%.4f", division), String.format(Locale.ROOT, "%.4f", total),
                String.format(Locale.ROOT, "%.1f", lps), String.format(Locale.ROOT, "%.4f", aceleracion),
                String.format(Locale.ROOT, "%.2f", eficiencia)});
    }

    /** Lo mismo que hace la versión secuencial, para tener la línea base del experimento. */
    private static ResultadoParcial procesarSecuencial(Consulta consulta, Path salida, Path log)
            throws IOException {
        try (CSVWriter escritor = new CSVWriter(salida);
             ErrorLogger errores = new ErrorLogger(log)) {
            escritor.escribirEncabezado(consulta.getEncabezadoSalida());
            return new ProcesadorArchivo(consulta, escritor, errores).procesar(consulta.getArchivo(), 2);
        }
    }
}

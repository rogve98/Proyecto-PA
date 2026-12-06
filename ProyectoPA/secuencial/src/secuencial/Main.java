package secuencial;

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
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Versión secuencial: procesa el archivo completo en un solo hilo.
 *
 * Uso interactivo (pregunta todo):
 *     java -cp out secuencial.Main
 *
 * Uso con argumentos (para pruebas y mediciones):
 *     java -cp out secuencial.Main archivo.csv "1, 3, 5" "col1 <= 18" [carpetaSalida]
 *
 * Genera en la carpeta de salida:
 * - salida_secuencial.csv               registros filtrados con las columnas elegidas
 * - errores_secuencial.log              líneas que no se pudieron procesar
 * - secuencial_estadisticas.txt         top de sustancias y resumen (solo si es TEDS)
 * - secuencial_frecuencias_por_anio.csv datos para las gráficas (solo si es TEDS)
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== Procesamiento SECUENCIAL de CSV ===");
        try {
            Consulta consulta;
            Path carpeta;
            if (args.length >= 2) {
                Path archivo = Path.of(args[0]);
                consulta = Consulta.crear(archivo, args[1], args.length >= 3 ? args[2] : "");
                carpeta = args.length >= 4 ? Path.of(args[3]) : archivo.toAbsolutePath().getParent();
            } else {
                Consola consola = new Consola(new Scanner(System.in));
                Path archivo = consola.pedirArchivo();
                consulta = consola.pedirConsulta(archivo);
                carpeta = consola.pedirCarpetaSalida(archivo);
            }
            ejecutar(consulta, carpeta);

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
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Error: " + e.getMessage());
        } catch (SecurityException e) {
            System.err.println("Error de seguridad: " + e.getMessage());
        }
    }

    /** Procesa el archivo completo y muestra y guarda los resultados. */
    static void ejecutar(Consulta consulta, Path carpeta) throws IOException {
        Path salida = carpeta.resolve("salida_secuencial.csv");
        Path log = carpeta.resolve("errores_secuencial.log");

        System.out.println("\nArchivo:  " + consulta.getArchivo());
        System.out.println("Columnas: " + consulta.getTextoColumnas());
        System.out.println("Criterio: " + consulta.getTextoCriterio());
        System.out.println("Procesando...\n");

        long inicio = MedidorRendimiento.iniciar();
        ResultadoParcial resultado;
        try (CSVWriter escritor = new CSVWriter(salida);
             ErrorLogger errores = new ErrorLogger(log)) {
            escritor.escribirEncabezado(consulta.getEncabezadoSalida());
            ProcesadorArchivo procesador = new ProcesadorArchivo(consulta, escritor, errores);
            resultado = procesador.procesar(consulta.getArchivo(), 2);
        }
        double segundos = MedidorRendimiento.segundosTranscurridos(inicio);

        System.out.print(resultado.resumen(segundos));
        System.out.println("\nSalida:  " + salida.toAbsolutePath());
        System.out.println("Errores: " + log.toAbsolutePath());

        if (resultado.guardarEstadisticas(carpeta, "secuencial")) {
            System.out.println("Estadísticas: " + carpeta.resolve("secuencial_estadisticas.txt").toAbsolutePath());
            System.out.println();
            System.out.print(resultado.getEstadigrafo().reporte());
        } else {
            System.out.println("El archivo no tiene las columnas SUB1 y ADMYR: se omiten las estadísticas de sustancias.");
        }
    }
}

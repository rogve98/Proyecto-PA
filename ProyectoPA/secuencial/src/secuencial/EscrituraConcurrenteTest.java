package secuencial;

import comun.CSVWriter;
import comun.ErrorLogger;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class EscrituraConcurrenteTest {

    public static void main(String[] args)
            throws IOException, InterruptedException {

        Path rutaCSV = Path.of("../data/test_concurrente.csv");
        Path rutaLog = Path.of("../data/test_concurrente.log");

        int numeroHilos = 4;
        int registrosPorHilo = 100;

        Thread[] hilos = new Thread[numeroHilos];

        try (CSVWriter salida = new CSVWriter(rutaCSV);
             ErrorLogger logger = new ErrorLogger(rutaLog)) {

            salida.escribirEncabezado(
                    new String[]{"HILO", "REGISTRO"});

            for (int i = 0; i < numeroHilos; i++) {

                final int id = i;

                hilos[i] = new Thread(() -> {

                    try {

                        for (int j = 0; j < registrosPorHilo; j++) {

                            String[] registro = {
                                String.valueOf(id),
                                String.valueOf(j)
                            };

                            salida.escribirRegistro(registro);
                        }

                        logger.registrar(id + 1,
                                "Hilo " + id,
                                "Error simulado");

                    } catch (IOException e) {

                        System.out.println(e.getMessage());
                    }
                });

                hilos[i].start();
            }

            for (Thread hilo : hilos) {

                hilo.join();
            }
        }

        List<String> lineas = Files.readAllLines(rutaCSV);

        int esperados = numeroHilos * registrosPorHilo;

        Set<String> registrosEsperados = new HashSet<>();

        for (int i = 0; i < numeroHilos; i++) {
            for (int j = 0; j < registrosPorHilo; j++) {
                registrosEsperados.add(i + "," + j);
            }
        }

        Set<String> registrosObtenidos = new HashSet<>();

        if (!lineas.isEmpty()) {
            registrosObtenidos.addAll(
                    lineas.subList(1, lineas.size()));
        }

        System.out.println("Registros esperados: " + esperados);

        System.out.println("Registros obtenidos: "
                + (lineas.size() - 1));

        System.out.println("Cantidad correcta: "
                + (lineas.size() == esperados + 1));

        System.out.println("Encabezado correcto: "
                + (!lineas.isEmpty()
                && lineas.get(0).equals("HILO,REGISTRO")));

        System.out.println("Contenido correcto: "
                + registrosEsperados.equals(registrosObtenidos));

        List<String> errores = Files.readAllLines(rutaLog);

        Set<String> erroresEsperados = new HashSet<>();
        Set<String> erroresObtenidos = new HashSet<>();

        for (int i = 0; i < numeroHilos; i++) {
            erroresEsperados.add(
                    "Linea: " + (i + 1) + "\n"
                    + "Registro: Hilo " + i + "\n"
                    + "Motivo: Error simulado\n"
                    + "----------------------------------------");
        }

        for (int i = 0; i + 3 < errores.size(); i += 4) {
            erroresObtenidos.add(
                    String.join("\n", errores.subList(i, i + 4)));
        }

        System.out.println("Log correcto: "
                + (errores.size() == numeroHilos * 4
                && erroresEsperados.equals(erroresObtenidos)));
    }
}
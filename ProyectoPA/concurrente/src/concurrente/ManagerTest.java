package concurrente;

import comun.*;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class ManagerTest {

    public static void main(String[] args) throws Exception {

        Path entrada =
                Path.of("../data/test_procesamiento.csv");

        Path carpeta =
                Files.createTempDirectory("prueba-manager-");

        Path salida = carpeta.resolve("resultado.csv");
        Path log = carpeta.resolve("errores.log");

        try {

            CSVFilter filtro =
                    CSVFilterParser.parsear("col4 >= 18", 4);

            ColumnSelector selector =
                    ColumnSelectorParser.parsear("1,3", 4);

            DivisorCSV divisor = new DivisorCSV();

            int hilos = divisor.obtenerNumeroProcesadores();

            Manager manager = new Manager();

            long inicio = MedidorRendimiento.iniciar();

            ResultadoProcesamiento resultado =
                    manager.ejecutar(
                            entrada, salida, log,
                            filtro, selector, hilos);

            double tiempo =
                    MedidorRendimiento.segundosTranscurridos(inicio);

            ResultadoProcesamiento esperado =
                    new ResultadoProcesamiento(6, 3, 1, 2);

            System.out.println("Hilos solicitados: " + hilos);

            System.out.println(resultado);

            System.out.println("Contadores correctos: "
                    + resultado.equals(esperado));

            List<String> lineas =
                    new ArrayList<String>(
                            Files.readAllLines(salida));

            String encabezado = lineas.remove(0);

            Collections.sort(lineas);

            System.out.println("Encabezado correcto: "
                    + encabezado.equals("ID,SUSTANCIA"));

            System.out.println("Salida correcta: "
                    + lineas.equals(List.of(
                            "1,2", "3,2", "6,2")));

            String errores = Files.readString(log);

            System.out.println("Log correcto: "
                    + (errores.contains("Linea: 5")
                    && errores.contains("Linea: 6")
                    && errores.contains("4,2009,5")
                    && errores.contains("5,2010,3,abc")));

            System.out.println("Tiempo: " + tiempo + " s");

            System.out.println("Lineas por segundo: "
                    + MedidorRendimiento.lineasPorSegundo(
                            resultado.procesados(), tiempo));

        } finally {

            Files.deleteIfExists(salida);
            Files.deleteIfExists(log);
            Files.deleteIfExists(carpeta);
        }
    }
}
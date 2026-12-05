package concurrente;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;
import java.util.ArrayList;

public class DivisorCSVTest {

    public static void main(String[] args) {

        DivisorCSV divisor = new DivisorCSV();

        Path ruta = Path.of("../data/teds_test.csv");

        try {

            int procesadores = divisor.obtenerNumeroProcesadores();
                

            long registros = divisor.contarRegistros(ruta);

            System.out.println("Procesadores disponibles: "
                    + procesadores);

            System.out.println("Total de registros: "
                    + registros);

            Path carpeta = divisor.crearCarpetaTemporal();
            try {

                List<FragmentoCSV> partes = divisor.dividir(
                        ruta, procesadores, carpeta);

                System.out.println("Archivos creados: "
                        + partes.size());

                List<String> original =
                        Files.readAllLines(ruta);

                List<String> reconstruido =
                        new ArrayList<>();

                reconstruido.add(original.get(0));

                long totalDividido = 0;
                boolean encabezadosCorrectos = true;
                boolean numerosLineaCorrectos = true;
                boolean cantidadesCorrectas = true;

                for (FragmentoCSV parte : partes) {

                    Path rutaParte = parte.getRuta();

                    List<String> lineas =
                            Files.readAllLines(rutaParte);

                    long cantidad = lineas.size() - 1;

                    if (!lineas.get(0).equals(original.get(0))) {
                        encabezadosCorrectos = false;
                    }

                    if (parte.getPrimeraLinea() != totalDividido + 2) {
                        numerosLineaCorrectos = false;
                    }

                    if (cantidad != parte.getCantidadRegistros()) {
                        cantidadesCorrectas = false;
                    }

                    reconstruido.addAll(
                            lineas.subList(1, lineas.size()));

                    totalDividido += cantidad;

                    System.out.println(rutaParte.getFileName()
                            + ": " + cantidad
                            + " registros. Primera linea: "
                            + parte.getPrimeraLinea());
                }

                System.out.println("Total dividido: "
                        + totalDividido);

                System.out.println("Division correcta: "
                        + (totalDividido == registros
                        && partes.size() == procesadores));

                System.out.println("Encabezados correctos: "
                        + encabezadosCorrectos);

                System.out.println("Numeros de linea correctos: "
                        + numerosLineaCorrectos);

                System.out.println("Cantidades correctas: "
                        + cantidadesCorrectas);

                System.out.println("Contenido identico: "
                        + original.equals(reconstruido));

            } finally {

                divisor.eliminarTemporales(carpeta);
            }

            System.out.println("Carpeta eliminada: "
                    + !Files.exists(carpeta));

        } catch (IOException e) {

            System.out.println(e.getMessage());
        }
    }
}
package comun.estadistica;

import comun.CSVReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Pruebas de la clase Estadigrafo: top de sustancias, agrupación por año
 * y combinación de resultados parciales.
 */
public class EstadigrafoTest {

    // Encabezado y registros de prueba: ANIO, SUSTANCIA, EDAD
    private static final String[] ENCABEZADO = {"ANIO", "SUSTANCIA", "EDAD"};
    private static final String[][] REGISTROS = {
            {"2006", "2", "5"},
            {"2006", "2", "7"},
            {"2006", "4", "3"},
            {"2006", "5", "-9"},
            {"2007", "4", "6"},
            {"2007", "4", "8"},
            {"2007", "2", "4"},
            {"2007", "-9", "5"},
            {"2007", "7", "9"},
            {"2008", "5", "2"},
    };

    public static void main(String[] args) {

        System.out.println("\n--- PRUEBA 1: TOP 3 DE SUSTANCIAS ---");
        pruebaTopSustancias();

        System.out.println("\n--- PRUEBA 2: FRECUENCIAS POR AÑO ---");
        pruebaFrecuenciasPorAnio();

        System.out.println("\n--- PRUEBA 3: COMBINAR RESULTADOS PARCIALES ---");
        pruebaCombinar();

        System.out.println("\n--- PRUEBA 4: COLUMNAS INVÁLIDAS ---");
        pruebaColumnasInvalidas();

        System.out.println("\n--- PRUEBA 5: ARCHIVO TEDS EN 4 PARTES ---");
        pruebaArchivoTeds();
    }

    private static Estadigrafo nuevo() {
        return new Estadigrafo(ENCABEZADO, 1, 0, 2);
    }

    public static void pruebaTopSustancias() {
        Estadigrafo e = nuevo();
        for (String[] r : REGISTROS) e.registrar(r);

        // Frecuencias: 2 -> 3, 4 -> 3, 5 -> 2, 7 -> 1 (el -9 no cuenta)
        List<Map.Entry<String, Long>> top = e.topSustancias(3);
        System.out.println("Top 3: " + top);

        verificar("10 registros procesados", e.getRegistros() == 10);
        verificar("1 sustancia faltante", e.getSustancia().getFaltantes() == 1);
        verificar("Primer lugar: 2 con 3 (empate con 4, gana el código menor)",
                top.get(0).getKey().equals("2") && top.get(0).getValue() == 3);
        verificar("Segundo lugar: 4 con 3",
                top.get(1).getKey().equals("4") && top.get(1).getValue() == 3);
        verificar("Tercer lugar: 5 con 2",
                top.get(2).getKey().equals("5") && top.get(2).getValue() == 2);
        verificar("Proporción de 2 = 3/9", cerca(e.getSustancia().proporcion("2"), 3.0 / 9));
        verificar("Top 10 devuelve solo 4", e.topSustancias(10).size() == 4);
    }

    public static void pruebaFrecuenciasPorAnio() {
        Estadigrafo e = nuevo();
        for (String[] r : REGISTROS) e.registrar(r);

        Map<String, Map<String, Long>> porAnio = e.frecuenciasPorAnio();
        System.out.println("Por año: " + porAnio);

        verificar("3 años", porAnio.size() == 3);
        verificar("2006: sustancia 2 = 2", porAnio.get("2006").get("2") == 2);
        verificar("2007: sustancia 4 = 2", porAnio.get("2007").get("4") == 2);
        verificar("2007 sin el -9: total 4", e.totalAnio("2007") == 4);
        verificar("Top 1 de 2007 = 4", e.topSustancias("2007", 1).get(0).getKey().equals("4"));
        verificar("Año inexistente: top vacío", e.topSustancias("1999", 3).isEmpty());
        verificar("Media de EDAD = 49/9", cerca(e.getColumna(2).getMedia(), 49.0 / 9));
    }

    public static void pruebaCombinar() {
        Estadigrafo completo = nuevo();
        for (String[] r : REGISTROS) completo.registrar(r);

        // Tres Workers con partes de distinto tamaño
        int[] cortes = {0, 3, 4, REGISTROS.length};
        Estadigrafo combinado = nuevo();
        for (int p = 0; p < 3; p++) {
            Estadigrafo parcial = nuevo();
            for (int i = cortes[p]; i < cortes[p + 1]; i++) parcial.registrar(REGISTROS[i]);
            combinado.combinar(parcial);
        }

        verificar("Mismos registros", combinado.getRegistros() == completo.getRegistros());
        verificar("Mismo top 3", combinado.topSustancias(3).equals(completo.topSustancias(3)));
        verificar("Mismas frecuencias por año",
                combinado.frecuenciasPorAnio().equals(completo.frecuenciasPorAnio()));
        verificar("Misma media de EDAD",
                cerca(combinado.getColumna(2).getMedia(), completo.getColumna(2).getMedia()));

        try {
            combinado.combinar(new Estadigrafo(ENCABEZADO, 2, 0));
            verificar("Rechaza columnas distintas", false);
        } catch (IllegalArgumentException ex) {
            verificar("Rechaza columnas distintas", true);
        }
    }

    public static void pruebaColumnasInvalidas() {
        try {
            new Estadigrafo(ENCABEZADO, 1, 5);
            verificar("Rechaza índice fuera del encabezado", false);
        } catch (IllegalArgumentException ex) {
            verificar("Rechaza índice fuera del encabezado", true);
        }
        try {
            Estadigrafo.indice(ENCABEZADO, "NO_EXISTE");
            verificar("Rechaza nombre de columna inexistente", false);
        } catch (IllegalArgumentException ex) {
            verificar("Rechaza nombre de columna inexistente", true);
        }
    }

    public static void pruebaArchivoTeds() {
        Path ruta = Path.of("../data/teds_small.csv");
        int partes = 4;

        try (CSVReader lector = new CSVReader(ruta)) {
            String[] enc = lector.getEncabezado();
            int sub1 = Estadigrafo.indice(enc, "SUB1");
            int anio = Estadigrafo.indice(enc, "ADMYR");
            int edad = Estadigrafo.indice(enc, "AGE");

            Estadigrafo completo = new Estadigrafo(enc, sub1, anio, edad);
            Estadigrafo[] parciales = new Estadigrafo[partes];
            for (int p = 0; p < partes; p++) {
                parciales[p] = new Estadigrafo(enc, sub1, anio, edad);
            }

            String[] registro;
            long i = 0;
            while ((registro = lector.leerRegistro()) != null) {
                completo.registrar(registro);
                parciales[(int) (i++ % partes)].registrar(registro);
            }

            Estadigrafo combinado = new Estadigrafo(enc, sub1, anio, edad);
            for (Estadigrafo parcial : parciales) combinado.combinar(parcial);

            verificar("Mismo top 3 en 4 partes",
                    combinado.topSustancias(3).equals(completo.topSustancias(3)));
            verificar("Mismas frecuencias por año en 4 partes",
                    combinado.frecuenciasPorAnio().equals(completo.frecuenciasPorAnio()));

            Path salida = Files.createTempFile("frecuencias_por_anio", ".csv");
            combinado.guardarFrecuenciasPorAnio(salida);
            List<String> lineas = Files.readAllLines(salida);
            verificar("CSV por año con encabezado ADMYR,SUB1",
                    lineas.get(0).equals("ADMYR,SUB1,frecuencia,proporcion"));
            Files.delete(salida);

            System.out.print(combinado.reporte());

        } catch (IOException e) {
            System.err.println("Prueba fallida: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------ utilerías

    private static boolean cerca(double a, double b) {
        return Math.abs(a - b) <= 1e-9 * Math.max(1, Math.abs(b));
    }

    private static void verificar(String descripcion, boolean correcto) {
        System.out.println(descripcion + ": " + correcto);
    }
}

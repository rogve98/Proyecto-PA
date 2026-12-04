package comun.estadistica;

import comun.CSVReader;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Pruebas de la clase EstadisticaColumna.
 * Los valores esperados de las pruebas 1 y 7 se verificaron con NumPy
 * (mean, var con ddof=1, median y percentile).
 */
public class EstadisticaColumnaTest {

    private static final double TOLERANCIA = 1e-9;

    public static void main(String[] args) {

        System.out.println("\n--- PRUEBA 1: DATOS CONOCIDOS ---");
        pruebaDatosConocidos();

        System.out.println("\n--- PRUEBA 2: FALTANTES DE TEDS ---");
        pruebaFaltantes();

        System.out.println("\n--- PRUEBA 3: COMBINAR RESULTADOS PARCIALES ---");
        pruebaCombinar();

        System.out.println("\n--- PRUEBA 4: COLUMNA DE TEXTO ---");
        pruebaColumnaTexto();

        System.out.println("\n--- PRUEBA 5: REGISTRO SIN LA COLUMNA ---");
        pruebaRegistroCorto();

        System.out.println("\n--- PRUEBA 6: DEMASIADOS VALORES DISTINTOS ---");
        pruebaDesbordamiento();

        System.out.println("\n--- PRUEBA 7: ARCHIVO TEDS EN 4 PARTES ---");
        pruebaArchivoTeds();
    }

    public static void pruebaDatosConocidos() {
        EstadisticaColumna e = new EstadisticaColumna(0, "X");
        for (String v : new String[]{"2", "4", "4", "4", "5", "5", "7", "9"}) {
            e.agregarValor(v);
        }
        verificar("Media = 5", cerca(e.getMedia(), 5));
        verificar("Varianza muestral = 32/7", cerca(e.getVarianza(), 32.0 / 7));
        verificar("Mediana = 4.5", cerca(e.mediana(), 4.5));
        verificar("Q1 = 4", cerca(e.primerCuartil(), 4));
        verificar("Q3 = 5.5", cerca(e.tercerCuartil(), 5.5));
        verificar("Moda = 4", e.modas().equals(List.of("4")));
        verificar("Proporción de 4 = 3/8", cerca(e.proporcion("4"), 3.0 / 8));
    }

    public static void pruebaFaltantes() {
        EstadisticaColumna e = new EstadisticaColumna(0, "EDAD", EstadisticaColumna.FALTANTES_TEDS);
        for (String v : new String[]{"3", "-9", "5", "", "7"}) {
            e.agregarValor(v);
        }
        verificar("3 válidos", e.getValidos() == 3);
        verificar("2 faltantes", e.getFaltantes() == 2);
        verificar("Media = 5 (sin contar -9)", cerca(e.getMedia(), 5));
    }

    public static void pruebaCombinar() {
        String[] datos = {"1", "8", "3", "3", "10", "2", "6", "3", "7", "4", "-9", "5"};

        EstadisticaColumna completo = new EstadisticaColumna(0, "X", EstadisticaColumna.FALTANTES_TEDS);
        for (String v : datos) completo.agregarValor(v);

        // Simula tres Workers con partes de distinto tamaño
        EstadisticaColumna[] partes = new EstadisticaColumna[3];
        int[] cortes = {0, 2, 7, datos.length};
        for (int p = 0; p < 3; p++) {
            partes[p] = new EstadisticaColumna(0, "X", EstadisticaColumna.FALTANTES_TEDS);
            for (int i = cortes[p]; i < cortes[p + 1]; i++) partes[p].agregarValor(datos[i]);
        }

        // El Manager combina
        EstadisticaColumna combinado = new EstadisticaColumna(0, "X", EstadisticaColumna.FALTANTES_TEDS);
        for (EstadisticaColumna parte : partes) combinado.combinar(parte);

        verificar("Mismos válidos", combinado.getValidos() == completo.getValidos());
        verificar("Mismos faltantes", combinado.getFaltantes() == completo.getFaltantes());
        verificar("Misma media", cerca(combinado.getMedia(), completo.getMedia()));
        verificar("Misma varianza", cerca(combinado.getVarianza(), completo.getVarianza()));
        verificar("Misma mediana", cerca(combinado.mediana(), completo.mediana()));
        verificar("Misma frecuencia de 3", combinado.frecuencia("3") == completo.frecuencia("3"));

        try {
            combinado.combinar(new EstadisticaColumna(1, "Y"));
            verificar("Rechaza otra columna", false);
        } catch (IllegalArgumentException ex) {
            verificar("Rechaza otra columna", true);
        }
    }

    public static void pruebaColumnaTexto() {
        EstadisticaColumna e = new EstadisticaColumna(0, "NACIONALIDAD");
        for (String v : new String[]{"mexicano", "chileno", "mexicano"}) {
            e.agregarValor(v);
        }
        verificar("No es numérica", !e.esNumerica());
        verificar("Frecuencia de mexicano = 2", e.frecuencia("mexicano") == 2);
        verificar("Mediana no disponible", Double.isNaN(e.mediana()));
    }

    public static void pruebaRegistroCorto() {
        EstadisticaColumna e = new EstadisticaColumna(2, "C");
        e.registrar(new String[]{"1", "2", "3"});
        e.registrar(new String[]{"1", "2"});
        verificar("1 válido", e.getValidos() == 1);
        verificar("1 fuera de rango", e.getFueraDeRango() == 1);
    }

    public static void pruebaDesbordamiento() {
        EstadisticaColumna e = new EstadisticaColumna(0, "CONTINUA");
        for (int i = 0; i <= EstadisticaColumna.MAX_VALORES_DISTINTOS; i++) {
            e.agregarValor(Integer.toString(i));
        }
        verificar("Frecuencias no disponibles", !e.frecuenciasDisponibles());
        verificar("La media sí se calcula", cerca(e.getMedia(), EstadisticaColumna.MAX_VALORES_DISTINTOS / 2.0));
    }

    public static void pruebaArchivoTeds() {
        Path ruta = Path.of("../data/teds_small.csv");
        int partes = 4;

        try (CSVReader lector = new CSVReader(ruta)) {
            String[] encabezado = lector.getEncabezado();
            int col = indiceDe(encabezado, "AGE");

            EstadisticaColumna completo = new EstadisticaColumna(col, "AGE", EstadisticaColumna.FALTANTES_TEDS);
            EstadisticaColumna[] parciales = new EstadisticaColumna[partes];
            for (int p = 0; p < partes; p++) {
                parciales[p] = new EstadisticaColumna(col, "AGE", EstadisticaColumna.FALTANTES_TEDS);
            }

            String[] registro;
            long i = 0;
            while ((registro = lector.leerRegistro()) != null) {
                completo.registrar(registro);
                parciales[(int) (i++ % partes)].registrar(registro);
            }

            EstadisticaColumna combinado = new EstadisticaColumna(col, "AGE", EstadisticaColumna.FALTANTES_TEDS);
            for (EstadisticaColumna parcial : parciales) combinado.combinar(parcial);

            verificar("Misma media en 4 partes", cerca(combinado.getMedia(), completo.getMedia()));
            verificar("Misma varianza en 4 partes", cerca(combinado.getVarianza(), completo.getVarianza()));
            verificar("Misma mediana en 4 partes", cerca(combinado.mediana(), completo.mediana()));
            System.out.print(combinado.reporte());

        } catch (IOException e) {
            System.err.println("Prueba fallida: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------ utilerías

    private static int indiceDe(String[] encabezado, String nombre) {
        for (int i = 0; i < encabezado.length; i++) {
            if (encabezado[i].equals(nombre)) return i;
        }
        throw new IllegalArgumentException("No existe la columna " + nombre);
    }

    private static boolean cerca(double a, double b) {
        return Math.abs(a - b) <= TOLERANCIA * Math.max(1, Math.abs(b));
    }

    private static void verificar(String descripcion, boolean correcto) {
        System.out.println(descripcion + ": " + correcto);
    }
}

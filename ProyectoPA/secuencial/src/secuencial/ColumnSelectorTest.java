package secuencial;

import comun.ColumnSelector;
import java.util.Arrays;

/**
 * Clase de pruebas funcionales para ColumnSelector.
 *
 * Verifica la selección de columnas, la conservación del
 * orden, el tratamiento de campos vacíos y la protección
 * del estado interno mediante copias defensivas.
 *
 * También comprueba el manejo de argumentos inválidos
 * y de índices incompatibles con los registros.
 *
 * Las pruebas se ejecutan sin bibliotecas externas.
 *
 * @version 1.0
 */
public class ColumnSelectorTest {

    public static void main(String[] args){

        String[] registro = {"15", "2006", "2", "35", "1"};

        // Prueba 1: selección específica
        probar(
                new int[]{0, 2},
                registro,
                new String[]{"15", "2"}
        );

        // Prueba 2: todas las columnas.
        probar(
                new int[]{0, 1, 2, 3, 4},
                registro,
                registro
        );

        // Prueba 3: orden diferente.
        probar(
                new int[]{4, 2, 0},
                registro,
                new String[]{"1", "2", "15"}
        );

        // Prueba 4: una columna.
        probar(
                new int[]{1},
                registro,
                new String[]{"2006"}
        );

        // Prueba 5: campos vacíos.
        probar(
                new int[]{0, 2},
                new String[]{"", "2006", ""},
                new String[]{"", ""}
        );

        // Prueba 6: encapsulamiento.
        pruebaEncapsulamiento(registro);

        // Prueba 7: índice negativo.
        probarInvalida(() ->
                new ColumnSelector(new int[]{-1}));

        // Prueba 8: selección vacía.
        probarInvalida(() ->
                new ColumnSelector(new int[]{}));

        // Prueba 9: índice fuera de rango.
        probarInvalida(() ->
                new ColumnSelector(new int[]{5})
                        .seleccionar(registro));

        // Prueba 10: registro nulo.
        probarInvalida(() ->
                new ColumnSelector(new int[]{0})
                        .seleccionar(null));
    }

    private static void probar(
            int[] indices,
            String[] registro,
            String[] esperado) {

        ColumnSelector selector =
                new ColumnSelector(indices);

        String[] resultado =
                selector.seleccionar(registro);

        System.out.println(
                Arrays.toString(indices) + ": "
                        + (Arrays.equals(resultado, esperado)
                        ? "OK" : "FALLO")
        );
    }

    private static void pruebaEncapsulamiento(
            String[] registro) {

        int[] indices = {0, 2};

        ColumnSelector selector =
                new ColumnSelector(indices);

        indices[0] = 4;

        String[] resultado =
                selector.seleccionar(registro);

        System.out.println(
                "Encapsulamiento: "
                        + (Arrays.equals(resultado,
                        new String[]{"15", "2"})
                        ? "OK" : "FALLO")
        );
    }

    private static void probarInvalida(Runnable prueba) {

        try {
            prueba.run();
            System.out.println("FALLO");

        } catch (IllegalArgumentException e) {
            System.out.println("OK: " + e.getMessage());
        }
    }
}

package secuencial;

import comun.ColumnSelector;
import comun.ColumnSelectorParser;
import java.util.Arrays;

/**
 * Clase de pruebas funcionales para ColumnSelectorParser.
 *
 * Verifica la interpretación de expresiones de selección,
 * incluyendo columnas específicas, el comodín "*",
 * espacios y diferentes órdenes de selección.
 *
 * Comprueba también el rechazo de expresiones inválidas,
 * columnas duplicadas e índices fuera de rango.
 *
 * Las pruebas se ejecutan sin bibliotecas externas.
 *
 * @version 1.0
 */
public class ColumnSelectorParserTest {

    private static final String[] REGISTRO = {
            "15", "2006", "2", "35", "1"
    };

    public static void main(String[] args) {

        probar("*", REGISTRO);
        probar("1,3", new String[]{"15", "2"});
        probar("5,3,1", new String[]{"1", "2", "15"});
        probar("2", new String[]{"2006"});
        probar(" 1, 3 ", new String[]{"15", "2"});

        probarInvalida("0,2");
        probarInvalida("1,6");
        probarInvalida("1,1,3");
        probarInvalida("1,,3");
        probarInvalida("1,3,");
        probarInvalida("a,2");
        probarInvalida("*,2");
        probarInvalida("-1");
        probarInvalida("");
        probarInvalida(null);
    }

    private static void probar(
            String expresion, String[] esperado) {

        ColumnSelector selector =
                ColumnSelectorParser.parsear(
                        expresion, REGISTRO.length);

        String[] resultado =
                selector.seleccionar(REGISTRO);

        System.out.println(
                expresion + ": "
                        + (Arrays.equals(resultado, esperado)
                        ? "OK" : "FALLO")
        );
    }

    private static void probarInvalida(String expresion) {

        try {
            ColumnSelectorParser.parsear(
                    expresion, REGISTRO.length);

            System.out.println(expresion + ": FALLO");

        } catch (IllegalArgumentException e) {
            System.out.println(expresion + ": OK");
        }
    }
}
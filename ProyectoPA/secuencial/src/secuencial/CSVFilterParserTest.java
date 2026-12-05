package secuencial;

import comun.CSVFilter;
import comun.CSVFilterParser;

/**
 * Clase de pruebas funcionales de CSVFilterParser.
 *
 * Verifica la interpretación de expresiones válidas,
 * la construcción de filtros y el rechazo de expresiones
 * sintáctica o semánticamente incorrectas.
 *
 * @version 1.0
 */
public class CSVFilterParserTest {

    public static void main(String[] args){

        String[] registro = {
                "1", "mexicano", "-9", "25", ""
        };

        probar("col4 >= 18", registro, true);
        probar("col4 < 18", registro, false);
        probar("col2 = \"mexicano\"", registro, true);
        probar("col2 != \"mexicano\"", registro, false);
        probar("col3 = -9", registro, true);
        probar("col4 = 25.0", registro, true);
        probar("col5 = \"\"", registro, true);
        probar("  col4>=18  ", registro, true);

        probarInvalida("col0 = 5");
        probarInvalida("col6 = 5");
        probarInvalida("col2 > \"mexicano\"");
        probarInvalida("col2 = mexicano");
        probarInvalida("col4 == 18");
        probarInvalida("col4 >");
        probarInvalida("col4 = \"18");
        probarInvalida("");
        probarInvalida(null);
    }

    private static void probar(
            String expresion,
            String[] registro,
            boolean esperado
    ){
        CSVFilter filtro = CSVFilterParser.parsear(
                expresion, registro.length);

        boolean resultado = filtro.cumple(registro);

        System.out.println(
                expresion + ": "
                        + (resultado == esperado ? "OK" : "FALLO"));
    }

    private static void probarInvalida(String expresion){

        try {
            CSVFilterParser.parsear(expresion, 5);

            System.out.println(expresion + ": FALLO");
        } catch (IllegalArgumentException e){

            System.out.println(expresion + ": OK");
        }
    }
}

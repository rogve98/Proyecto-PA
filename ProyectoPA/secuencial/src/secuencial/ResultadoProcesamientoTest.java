package secuencial;

import comun.ResultadoProcesamiento;

/**
 * Clase de pruebas funcionales para ResultadoProcesamiento.
 *
 * Verifica la combinación de resultados parciales,
 * la existencia de un elemento neutro y el cumplimiento
 * del invariante de los contadores.
 *
 * Comprueba también el rechazo de contadores negativos
 * y de configuraciones inconsistentes.
 *
 * Las pruebas se ejecutan sin bibliotecas externas.
 *
 * @version 1.0
 */
public class ResultadoProcesamientoTest {

    public static void main(String[] args) {

        ResultadoProcesamiento r1 =
                new ResultadoProcesamiento(100, 70, 25, 5);

        ResultadoProcesamiento r2 =
                new ResultadoProcesamiento(100, 60, 30, 10);

        ResultadoProcesamiento r3 =
                new ResultadoProcesamiento(100, 80, 20, 0);

        ResultadoProcesamiento total =
                r1.combinar(r2).combinar(r3);

        ResultadoProcesamiento esperado =
                new ResultadoProcesamiento(300, 210, 75, 15);

        System.out.println("Combinación: "
                + (total.equals(esperado) ? "OK" : "FALLO"));

        ResultadoProcesamiento neutro =
                new ResultadoProcesamiento(0, 0, 0, 0);

        System.out.println("Elemento neutro: "
                + (r1.combinar(neutro).equals(r1)
                ? "OK" : "FALLO"));

        try {
            new ResultadoProcesamiento(100, 70, 20, 5);
            System.out.println("Invariante: FALLO");

        } catch (IllegalArgumentException e) {
            System.out.println("Invariante: OK");
        }

        try {
            new ResultadoProcesamiento(100, 110, -10, 0);
            System.out.println("Negativos: FALLO");

        } catch (IllegalArgumentException e) {
            System.out.println("Negativos: OK");
        }
    }
}
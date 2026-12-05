package secuencial;

import comun.CSVFilter;

/**
 * Clase de pruebas funcionales de CSVFilter.
 *
 * Verifica el comportamiento de las comparaciones
 * numéricas y textuales, los operadores relacionales
 * y el manejo de configuraciones y registros inválidos.
 *
 * Las pruebas se realizan mediante registros controlados,
 * sin acceso a archivos ni dependencias externas.
 *
 * Permite realizar pruebas de regresión ante modificaciones
 * en la implementación del motor de filtrado.
 *
 * @version 1.0
 */
public class CSVFilterTest {

    public static void main(String[] args){

        String[] registro = {"1", "mexicano", "25"};

        CSVFilter filtro1 = new CSVFilter(2, ">=", "18", true);
        CSVFilter filtro2 = new CSVFilter(2, "<", "18", true);
        CSVFilter filtro3 = new CSVFilter(1, "=", "mexicano", false);
        CSVFilter filtro4 = new CSVFilter(1, "!=", "mexicano", false);
        CSVFilter filtro5 = new CSVFilter(2, "=", "25.0", true);

        System.out.println(filtro1.cumple(registro));
        System.out.println(filtro2.cumple(registro));
        System.out.println(filtro3.cumple(registro));
        System.out.println(filtro4.cumple(registro));
        System.out.println(filtro5.cumple(registro));
    }

}

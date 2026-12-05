package secuencial;

import comun.CSVValidator;

/**
 * Clase de pruebas funcionales de CSVValidator.
 *
 * Evalúa la validación estrcutural mediante registros
 * correctos, campos vacíos, cantidades incorrectas de
 * columnas y referencias nulas.
 */
public class CSVValidatorTest {

    public static void main(String[] args){

        CSVValidator validador = new CSVValidator(3);

        System.out.println(validador.esValido(
                new String[]{"1", "2006", "2"}));

        System.out.println(validador.esValido(
                new String[]{"1", "", "2"}));

        System.out.println(validador.esValido(
                new String[]{"1", "2006", ""}));

        System.out.println(validador.esValido(
                new String[]{"1", "2006"}));

        System.out.println(validador.esValido(
                new String[]{"1", "2006", "2", "4"}));

        System.out.println(validador.esValido(null));
    }
}

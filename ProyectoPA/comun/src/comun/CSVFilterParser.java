package comun;

import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.math.BigDecimal;

/**
 * Clase de utilidad encargada de interpretar expresiones
 * de filtrado introducidas por el usuario.
 *
 * Utiliza expresiones regulares para identificar la columna,
 * el operador relacional y el valor de referencia.
 *
 * Valida la expresión y construye una instancia de CSVFilter.
 * Las columnas introducidas por el usuario se numeran desde
 * uno y se convierten a índices internos comenzando en cero.
 *
 * @version 1.0
 */
public class CSVFilterParser {

    private static final Pattern PATRON = Pattern.compile(
            "^\\s*col(\\d+)\\s*(>=|<=|!=|=|>|<)\\s*(.*?)\\s*$"
    );

    private CSVFilterParser(){
    }

    /**
     * Interpreta una expresión de filtrado y construye
     * el filtro correspondiente.
     *
     * @param expresion condición de filtrado del usuario.
     * @param numeroColumnas cantidad de columnas del archivo CSV.
     * @return instancia de CSVFilter con la condición configurada.
     * @throws IllegalArgumentException si la expresión,
     *         la columna o la configuración del filtro es inválida.
     */
    public static CSVFilter parsear(String expresion,
                                   int numeroColumnas){

        if (expresion == null || expresion.isBlank()){
            throw new IllegalArgumentException(
                    "La expresión no puede estar vacía."
            );
        }

        if (numeroColumnas <= 0) {
            throw new IllegalArgumentException(
                    "Número de columnas inválido."
            );
        }


        Matcher matcher = PATRON.matcher(expresion);

        if (!matcher.matches()){
            throw new IllegalArgumentException(
                    "Formato de expresión inválido."
            );
        }

        // Extracción de los grupos de captura.
        int columna = Integer.parseInt(matcher.group(1));
        String operador = matcher.group(2);
        String valor = matcher.group(3);

        // Validación del rango de columnas.
        if (columna < 1 || columna > numeroColumnas){
            throw new IllegalArgumentException(
                    "Columna fuera de rango:" + columna
            );
        }

        // Conversión al sistema de índices en Java.
        int indice = columna - 1;

        // Identificación del tipo de comparación.
        boolean numerico = !esTexto(valor);

        if (numerico){
            validarNumero(valor);
        } else {
            valor = valor.substring(1, valor.length() - 1);
        }

        return new CSVFilter(
                indice, operador, valor, numerico
        );
    }

    private static boolean esTexto(String valor){

        return valor.length() >= 2
                && valor.startsWith("\"")
                && valor.endsWith("\"")
                && valor.substring(1, valor.length() - 1).indexOf('"') == -1;
    }


    private static void validarNumero(String valor){

        try {
            new BigDecimal(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Valor numérico inválido: " + valor, e
            );
        }
    }
}

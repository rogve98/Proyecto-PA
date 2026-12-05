package comun;

import java.math.BigDecimal;

/**
 * Clase encargada de evaluar condiciones de filtrado
 * sobre registros de un archivo CSV.
 *
 * Permite realizar comparaciones numéricas y textuales
 * sobre una columna específica mediante operadores
 * relacionales.
 *
 * Las comparaciones numéricas utilizan BigDecimal
 * para preservar la precisión de los valores decimales.
 *
 * La configuración del filtro es inmutable, por lo que
 * una instancia puede compartirse entre múltiples hilos
 * sin requerir sincronización.
 *
 * @version 1.0
 */

public class CSVFilter {
    // Índice de la columna sobre la que se aplica el filtro.
    private final int indiceColumna;
    // Operador relacional de la condición.
    private final String operador;
    // Valor de la referencia para la comparación.
    private final String valor;
    // Índice si la comparación es numérica o textual.
    private final boolean numerico;
    // Representación numérica del valor de referencia.
    private final BigDecimal valorNumerico;

    /**
     * Inicializa y valida la configuración del filtro.
     *
     * @param indiceColumna índice de la columna, comenzando en cero.
     * @param operador operador relacional de la condición.
     * @param valor valor de referencia para la comparación.
     * @param numerico true para comparaciones numéricas;
     *                 false para comparaciones textuales.
     * @throws IllegalArgumentException si el índice es negativo,
     * el operador no es válido, los argumentos son nulos, o el
     * operador es incompatible con el tipo de comparación.
     * @throws NumberFormatException si el valor de referencia
     * no puede interpretarse como un número.
     */
    public CSVFilter (int indiceColumna,
                      String operador,
                      String valor,
                      boolean numerico){

        if (indiceColumna < 0){
            throw new IllegalArgumentException(
                    "El operador y e valor no pueden ser nulos."
            );
        }

        switch (operador){
            case "=", "!=", ">", "<", ">=", "<=" -> {}
            default -> throw new IllegalArgumentException(
                    "Operador no reconocido."
            );
        }

        if (!numerico && !operador.equals("=") && !operador.equals("!=")){

            throw new IllegalArgumentException(
                    "Operador no permitido para texto."
            );
        }

        this.indiceColumna = indiceColumna;
        this.operador = operador;
        this.valor = valor;
        this.numerico = numerico;

        this.valorNumerico = numerico ? new BigDecimal(valor) : null;
    }

    /**
     * Evalúa si un registro satisface la condición de filtrado.
     *
     * @param registro arreglo con los campos del registro CSV.
     * @return true si el registro cumple con la condición;
     *         false si no la cumple.
     * @throws IllegalArgumentException si el registro es nulo
     * o no contiene la columna solicitada.
     * @throws NumberFormatException si el campo no puede interpretarse
     * numéricamente cuando es requerido.
     */
    public boolean cumple(String[] registro){

        if (registro == null || indiceColumna >= registro.length){

            throw new IllegalArgumentException(
                    "Registro incompatible con el filtro."
            );
        }

        String campo = registro[indiceColumna];

        if (numerico) {
            return compararNumeros(campo);
        }

        return compararTexto(campo);
    }

    /**
     * Comparar numéricamente un campo con el valor de referencia
     * mediante el operador relacional configurado.
     *
     * @param campo valor del campo que se desea evaluar.
     * @return resultado booleano de la comparación.
     *
     * @throws NumberFormatException si el campo no contiene
     * un valor numérico válido.
     * @throws IllegalStateException si el operador no es válido.
     */
    private boolean compararNumeros(String campo){

        BigDecimal numero = new BigDecimal(campo.trim());
        int comparacion = numero.compareTo(valorNumerico);

        return switch (operador){
            case "=" -> comparacion == 0;
            case "!=" -> comparacion != 0;
            case ">" -> comparacion > 0;
            case "<" -> comparacion < 0;
            case ">=" -> comparacion >= 0;
            case "<=" -> comparacion <= 0;
            default -> throw new IllegalStateException(
                    "Operador inválido."
            );
        };
    }

    /**
     * Compara textualmente un campo con el valor de referencia.
     *
     * Admite operadores de igualdad y desigualdad.
     * La comparación distingue mayúsculas y minúsculas
     * y conserva los espacios originales.
     *
     * @param campo valor del campo que se desea evaluar.
     * @return resultado booleano de la comparación.
     *
     * @throws IllegalStateException si el operador no es
     * compatible con una comparación textual.
     */
    private boolean compararTexto(String campo) {

        return switch (operador) {
            case "="  -> campo.equals(valor);
            case "!=" -> !campo.equals(valor);
            default -> throw new IllegalStateException(
                    "Operador textual inválido."
            );
        };
    }
}

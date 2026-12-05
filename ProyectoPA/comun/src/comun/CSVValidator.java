package comun;

/**
 * Clase encargada de validar la estructura de los registros CSV.
 *
 * Verifica que cada registro contenga la misma cantidad de
 * campos que la definida por el encabezado del archivo.
 *
 * La validación es exactamente estructural, por lo que
 * admite campos vacíos y no evalúa el contenido semántico
 * de los registros.
 *
 * Es una clase inmutable que puede compartirse entre
 * múltiples hilos sin requerir sincronización.
 *
 * @version 1.0
 */

public class CSVValidator {

    // Número esperado de columnas por rergistro.
    private final int numColumnas;

    /**
     * Inicializa el validador con el número esperado de columnas.
     *
     * @param numColumnas cantidad esperada de campos.
     * @throws IllegalArgumentException si el número de
     *         columnas es menor o igual a cero.
     */
    public CSVValidator(int numColumnas){

        if (numColumnas <= 0){
            throw new IllegalArgumentException(
                    "El número de columnas debe ser positivo."
            );
        }
        this.numColumnas = numColumnas;
    }

    /**
     * Determina si un registro es estructuralmente válido.
     *
     * @param registro arreglo con los campos del registro.
     * @return true si el registro no es nulo y contiene
     *         el número esperado de columnas; false en caso
     *         contrari¿o.
     */
    public boolean esValido(String[] registro) {
        return  registro != null
                && registro.length == numColumnas;
    }
}

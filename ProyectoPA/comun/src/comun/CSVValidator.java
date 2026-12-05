package comun;

/**
 * Clase encargada de cerificar la estructura
 * de los registros de un archivo CSV.
 */

public class CSVValidator {

    private final int numColumnas;

    public CSVValidator(int numColumnas){

        if (numColumnas <= 0){
            throw new IllegalArgumentException(
                    "El número de columnas debe ser positivo."
            );
        }
        this.numColumnas = numColumnas;
    }

    public boolean esValido(String[] registro) {
        return  registro != null
                && registro.length == numColumnas;
    }
}

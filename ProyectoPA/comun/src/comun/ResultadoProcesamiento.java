package comun;

/**
 * Representa los contadores obtenidos durante
 * el procesamiento de un archivo CSV.
 *
 * Sus valores son inmutables y pueden combinarse
 * para consolidar resultados de múltiples Workers.
 *
 * @param procesados total de registros leídos.
 * @param aceptados registros escritos correctamente.
 * @param descartados registros que no cumplen el filtro.
 * @param invalidos registros que no pudieron procesarse.
 *
 * @version 1.0
 */
public record ResultadoProcesamiento(
        long procesados,
        long aceptados,
        long descartados,
        long invalidos) {

    /**
     * Valida la consistencia de los contadores del procesamiento.
     *
     * Garantiza que todos los contadores sean no negativos
     * y que el total de registros procesados corresponda
     * a la suma de los aceptados, descartados e inválidos.
     *
     * @throws IllegalArgumentException si algún contador
     * es negativo o no se satisface el invariante.
     */
    public ResultadoProcesamiento {

        if (procesados < 0 || aceptados < 0
                || descartados < 0 || invalidos < 0) {

            throw new IllegalArgumentException(
                    "Los contadores no pueden ser negativos.");
        }

        if (procesados != aceptados + descartados + invalidos) {

            throw new IllegalArgumentException(
                    "Los contadores son inconsistentes.");
        }
    }

    /**
     * Combina dos resultados de procesamiento.
     *
     * @param otro resultado parcial.
     * @return nuevo resultado con los contadores acumulados.
     */
    public ResultadoProcesamiento combinar(
            ResultadoProcesamiento otro) {

        return new ResultadoProcesamiento(
                procesados + otro.procesados(),
                aceptados + otro.aceptados(),
                descartados + otro.descartados(),
                invalidos + otro.invalidos()
        );
    }
}
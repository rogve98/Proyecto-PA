package comun;

/**
 * Clase encargada de realizar la proyección de columnas
 * sobre los registros de un archivo CSV.
 *
 * Permite seleccionar un subconjunto de columnas y conservar
 * el orden especificado por el usuario.
 *
 * Los índices internos comienzan en cero.
 *
 * La clase es inmutable y protege su estado interno mediante
 * una copia defensiva del arreglo de índices, por lo que una
 * misma instancia puede compartirse entre múltiples hilos
 * sin requerir sincronización.
 *
 * Puede utilizarse tanto para proyectar registros como
 * para seleccionar las columnas del encabezado.
 *
 * @version 1.0
 */
public final class ColumnSelector {

    // Índices de las columnas seleccionadas, en el orden solicitado.
    private final int[] indices;

    /**
     * Inicializa el selector con los índices de las columnas
     * que se desean conservar.
     *
     * Realiza una copia defensiva del arreglo recibido para
     * proteger el estado interno del objeto.
     *
     * @param indices índices de las columnas, comenzando en cero.
     * @throws IllegalArgumentException si el arreglo es nulo,
     * está vacío o contiene índices negativos.
     */
    public ColumnSelector(int[] indices){

        if (indices == null || indices.length == 0){
            throw new IllegalArgumentException(
                    "Debe seleccionar al menos una columna."
            );
        }

        for (int indice : indices) {
            if (indice < 0) {
                throw new IllegalArgumentException(
                        "Índice de la columna negativo."
                );
            }
        }

        this.indices = indices.clone();
    }

    /**
     * Proyecta un registro sobre las columnas seleccionadas.
     *
     * Construye un nuevo arreglo con los campos correspondientes
     * a los índices configurados, conservando su orden.
     *
     * El registro original no se modifica.
     *
     * @param registro arreglo con los campos del registro
     *                 o del encabezado.
     * @return nuevo arreglo con las columnas seleccionadas.
     * @throws IllegalArgumentException si el registro es nulo
     * o alguno de los índices excede sus dimensiones.
     */
    public String[] seleccionar(String[] registro){

        if (registro == null){
            throw new IllegalArgumentException(
                    "El registro no puede ser nulo."
            );
        }

        String[] resultado = new String[indices.length];

        for (int i = 0; i < indices.length; i++){

            if (indices[i] >= registro.length){
                throw new IllegalArgumentException(
                        "Índice fuera del registro."
                );
            }

            resultado[i] = registro[indices[i]];
        }

        return resultado;
    }
}

package comun;

public final class ColumnSelector {

    private final int[] indices;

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

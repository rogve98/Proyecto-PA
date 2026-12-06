package comun;

import java.util.HashSet;
import java.util.Set;

/**
 * Clase de utilidad encargada de interpretar las expresiones
 * de selección de columnas introducidas por el usuario.
 *
 * Admite listas de columnas separadas por comas y el
 * comodín "*" para seleccionar todas las columnas.
 *
 * Valida que los índices estén dentro del rango permitido
 * y que no existan columnas duplicadas.
 *
 * Convierte la numeración del usuario, que comienza en uno,
 * al sistema de índices de Java, que comienza en cero.
 *
 * Como resultado construye una instancia de ColumnSelector
 * con la configuración correspondiente.
 *
 * @version 1.0
 */
public final class ColumnSelectorParser {

    // Impide la creación de instancias de esta clase de utilidad.
    private ColumnSelectorParser(){}

    /**
     * Interpreta una expresión de selección de columnas
     * y construye el selector correspondiente.
     *
     * Conserva el orden solicitado por el usuario y admite
     * espacios alrededor de los índices.
     *
     * @param expresion selección de columnas separadas por comas
     *                  o "*" para seleccionar todas.
     * @param numColumnas cantidad total de columnas del CSV.
     * @return instancia de ColumnSelector configurada.
     * @throws IllegalArgumentException si la expresión es nula,
     * está vacía, contiene índices inválidos, duplicados
     * o columnas fuera del rango permitido.
     */
    public static ColumnSelector parsear(
            String expresion, int numColumnas){

        if (expresion == null || expresion.isBlank()){
            throw new IllegalArgumentException(
                    "La selección no puede estar vacía."
            );
        }

        if (numColumnas <= 0){
            throw new IllegalArgumentException(
                    "Número de columnas inválido."
            );
        }

        expresion = expresion.trim();

        // Caso especial. Todas las columnas.
        if (expresion.equals("*")){

            int[] indices = new int[numColumnas];

            for (int i = 0; i < numColumnas; i++){
                indices[i] = i;
            }

            return new ColumnSelector(indices);
        }

        // Caso general. Selección específica.
        String[] columnas = expresion.split(",", -1);

        int[] indices = new int[columnas.length];

        Set<Integer> utilizados = new HashSet<>();

        for (int i = 0; i < columnas.length; i++){

            int columna;

            try {
                columna = Integer.parseInt(columnas[i].trim());
            } catch (NumberFormatException e){
                throw new IllegalArgumentException(
                        "Columna inválida: " + columnas[i], e
                );
            }
            if (columna < 1 || columna > numColumnas) {
                throw new IllegalArgumentException(
                        "Columna fuera de rango: " + columna);
            }

            if (!utilizados.add(columna)) {
                throw new IllegalArgumentException(
                        "Columna duplicada: " + columna);
            }

            indices[i] = columna - 1;
        }

        return new ColumnSelector(indices);
    }

}

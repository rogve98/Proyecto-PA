package comun;

import java.util.HashSet;
import java.util.Set;

public final class ColumnSelectorParser {

    private ColumnSelectorParser(){
    }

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

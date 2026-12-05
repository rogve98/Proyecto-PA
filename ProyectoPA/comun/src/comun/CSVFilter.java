package comun;

import java.math.BigDecimal;

public class CSVFilter {
    private final int indiceColumna;
    private final String operador;
    private final String valor;
    private final boolean numerico;
    private final BigDecimal valorNumerico;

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
}

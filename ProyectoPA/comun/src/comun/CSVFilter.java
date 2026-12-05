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

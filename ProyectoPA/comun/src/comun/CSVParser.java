package comun;

import java.util.ArrayList;
import java.util.List;

/**
 * Analizador sintáctico de registros CSV.
 *
 * Interpreta los campos de un registro mediante una máquina
 * de estados finitos, distinguiendo entre delimitadores
 * y caracteres que forman parte del contenido.
 *
 * Admite campos vacíos, campos entrecomillados, comas dentro
 * de comillas y comillas escapadas mediante comillas dobles.
 *
 * Detecta registros sintácticamente incorrectos mediante
 * excepciones.
 *
 * No realiza operaciones de entrada/salida ni mantiene
 * estado mutable compartido, por lo que puede utilizarse
 * simultáneamente desde múltiples hilos.
 *
 * @author Rodrigo Vega
 * @version 1.0
 */
public final class CSVParser {

    /**
     * Estados de la máquina utilizada para interpretar
     * los caracteres de un registro CSV.
     */
    private enum Estado {
        INICIO_CAMPO,
        SIN_COMILLAS,
        ENTRE_COMILLAS,
        CIERRE_COMILLAS
    }

    // Impide la creación de instancias de esta clase utilitaria.
    private CSVParser() {}

    /**
     * Interpreta un registro CSV y devuelve sus campos.
     *
     * Recorre secuencialmente los caracteres del registro,
     * conservando los campos vacíos e interpretando las
     * comillas delimitadoras y escapadas.
     *
     * Su complejidad temporal es lineal respecto a la
     * longitud del registro.
     *
     * @param linea registro CSV que se desea interpretar.
     * @return arreglo con los campos interpretados.
     * @throws IllegalArgumentException si el registro es nulo
     *         o presenta una estructura sintáctica incorrecta.
     */
    public static String[] parsear(String linea) {

        if (linea == null) {
            throw new IllegalArgumentException(
                    "El registro no puede ser nulo.");
        }

        List<String> campos = new ArrayList<>();

        StringBuilder campo = new StringBuilder();

        Estado estado = Estado.INICIO_CAMPO;

        for (int i = 0; i < linea.length(); i++) {

            char caracter = linea.charAt(i);

            switch (estado) {

                case INICIO_CAMPO:

                    if (caracter == ',') {

                        campos.add("");

                    } else if (caracter == '"') {

                        estado = Estado.ENTRE_COMILLAS;

                    } else {

                        campo.append(caracter);

                        estado = Estado.SIN_COMILLAS;
                    }

                    break;

                case SIN_COMILLAS:

                    if (caracter == ',') {

                        campos.add(campo.toString());

                        campo.setLength(0);

                        estado = Estado.INICIO_CAMPO;

                    } else if (caracter == '"') {

                        throw new IllegalArgumentException(
                                "Comilla inesperada en el campo.");

                    } else {

                        campo.append(caracter);
                    }

                    break;

                case ENTRE_COMILLAS:

                    if (caracter == '"') {

                        estado = Estado.CIERRE_COMILLAS;

                    } else {

                        campo.append(caracter);
                    }

                    break;

                case CIERRE_COMILLAS:

                    if (caracter == '"') {

                        campo.append('"');

                        estado = Estado.ENTRE_COMILLAS;

                    } else if (caracter == ',') {

                        campos.add(campo.toString());

                        campo.setLength(0);

                        estado = Estado.INICIO_CAMPO;

                    } else {

                        throw new IllegalArgumentException(
                                "Carácter inesperado después "
                                        + "del cierre de comillas.");
                    }

                    break;
            }
        }

        if (estado == Estado.ENTRE_COMILLAS) {

            throw new IllegalArgumentException(
                    "Campo entrecomillado sin cerrar.");
        }

        campos.add(campo.toString());

        return campos.toArray(new String[0]);
    }
}
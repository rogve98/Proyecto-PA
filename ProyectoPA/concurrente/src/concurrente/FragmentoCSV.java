package concurrente;

import java.nio.file.Path;

/**
 * Representa un fragmento de un archivo CSV.
 * Almacena su ruta, numero de linea inicial en el archivo
 * original y cantidad de registros.
 */
public class FragmentoCSV {

    private final Path ruta;
    private final long primeraLinea;
    private final long cantidadRegistros;

    /**
     * @param ruta Ruta del subarchivo.
     * @param primeraLinea Linea original del primer registro.
     * @param cantidadRegistros Cantidad de registros del fragmento.
     */
    public FragmentoCSV(Path ruta, long primeraLinea,
                        long cantidadRegistros) {

        this.ruta = ruta;
        this.primeraLinea = primeraLinea;
        this.cantidadRegistros = cantidadRegistros;
    }

    /**
     * @return Ruta del fragmento.
     */
    public Path getRuta() {

        return ruta;
    }

    /**
     * @return Numero de linea original del primer registro.
     */
    public long getPrimeraLinea() {

        return primeraLinea;
    }

    /**
     * @return Cantidad de registros del fragmento.
     */
    public long getCantidadRegistros() {

        return cantidadRegistros;
    }
}
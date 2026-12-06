package comun;

import comun.estadistica.Estadigrafo;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Lo que pidió el usuario: el archivo de entrada, las columnas de interés
 * y el criterio de filtrado.
 *
 * Es inmutable, así que la misma instancia se puede compartir entre todos
 * los Workers sin sincronización.
 *
 * Las columnas y el criterio usan la misma notación del enunciado:
 * columnas "1, 3, 5" o "*", y criterio "col1 <= 18" o "col2 = \"mexicano\"".
 * Un criterio vacío significa "sin filtro" (pasan todos los registros).
 *
 * @version 1.0
 */
public final class Consulta {

    private final Path archivo;
    private final String[] encabezado;
    private final ColumnSelector selector;
    private final CSVFilter filtro;          // null = sin filtro
    private final String textoColumnas;
    private final String textoCriterio;

    private Consulta(Path archivo, String[] encabezado, ColumnSelector selector,
                     CSVFilter filtro, String textoColumnas, String textoCriterio) {
        this.archivo = archivo;
        this.encabezado = encabezado;
        this.selector = selector;
        this.filtro = filtro;
        this.textoColumnas = textoColumnas;
        this.textoCriterio = textoCriterio;
    }

    /**
     * Lee el encabezado del archivo y construye la consulta.
     *
     * @param archivo  ruta del CSV de entrada.
     * @param columnas columnas de interés, por ejemplo "1, 3, 5" o "*".
     * @param criterio criterio de filtrado, por ejemplo "col1 <= 18";
     *                 vacío o null para no filtrar.
     * @throws IOException si no se puede leer el encabezado.
     * @throws IllegalArgumentException si las columnas o el criterio son inválidos.
     */
    public static Consulta crear(Path archivo, String columnas, String criterio)
            throws IOException {
        return crear(archivo, leerEncabezado(archivo), columnas, criterio);
    }

    /** Igual que el anterior, con el encabezado ya leído. */
    public static Consulta crear(Path archivo, String[] encabezado,
                                 String columnas, String criterio) {
        ColumnSelector selector = ColumnSelectorParser.parsear(columnas, encabezado.length);
        CSVFilter filtro = null;
        String textoCriterio = "(sin filtro)";
        if (criterio != null && !criterio.isBlank()) {
            filtro = CSVFilterParser.parsear(criterio, encabezado.length);
            textoCriterio = criterio.strip();
        }
        return new Consulta(archivo, encabezado.clone(), selector, filtro,
                columnas.strip(), textoCriterio);
    }

    /** Lee solo la primera línea del archivo. */
    public static String[] leerEncabezado(Path archivo) throws IOException {
        try (CSVReader lector = new CSVReader(archivo)) {
            return lector.getEncabezado();
        }
    }

    // ------------------------------------------------------------ operaciones

    /** Encabezado del archivo de salida (solo las columnas de interés). */
    public String[] getEncabezadoSalida() {
        return selector.seleccionar(encabezado);
    }

    /**
     * Crea un estadígrafo de sustancias por año si el archivo tiene las
     * columnas SUB1 y ADMYR de TEDS; si no las tiene, devuelve null y el
     * programa sigue funcionando sin esas estadísticas.
     */
    public Estadigrafo crearEstadigrafo() {
        try {
            int sustancia = Estadigrafo.indice(encabezado, "SUB1");
            int anio = Estadigrafo.indice(encabezado, "ADMYR");
            return new Estadigrafo(encabezado, sustancia, anio);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Devuelve el filtro configurado para el procesamiento.
     *
     * @return filtro configurado, o null si no existe criterio.
     */
    public CSVFilter getFiltro() {
        return filtro;
    }


    /**
     * Devuelve el selector de columnas configurado.
     *
     * @return selector de columnas.
     */
    public ColumnSelector getSelector() {
        return selector;
    }

    // ---------------------------------------------------------------- consultas

    public Path getArchivo()            { return archivo; }
    public String[] getEncabezado()     { return encabezado.clone(); }
    public int getNumeroColumnas()      { return encabezado.length; }
    public String getTextoColumnas()    { return textoColumnas; }
    public String getTextoCriterio()    { return textoCriterio; }
}

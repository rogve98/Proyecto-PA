package comun.estadistica;

import comun.CSVWriter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Estadígrafo del proyecto: recibe registros completos del CSV y calcula
 * - frecuencias absolutas y relativas de cada columna analizada,
 * - el top de sustancias más frecuentes,
 * - las frecuencias de sustancias agrupadas por año,
 * - y, en columnas numéricas, media, desviación, cuartiles, etc.
 *
 * Cada columna se resume con un objeto {@link EstadisticaColumna}.
 *
 * Uso en la versión concurrente (patrón Manager-Worker):
 * cada Worker crea su propio Estadigrafo, llama a {@link #registrar(String[])}
 * con cada registro de su subarchivo y lo devuelve al terminar; el Manager
 * une todos con {@link #combinar(Estadigrafo)}. La clase no está sincronizada
 * porque cada instancia la usa un solo hilo.
 *
 * <pre>
 *   String[] enc = lector.getEncabezado();
 *   Estadigrafo est = new Estadigrafo(enc,
 *           Estadigrafo.indice(enc, "SUB1"), Estadigrafo.indice(enc, "ADMYR"));
 *   while ((registro = lector.leerRegistro()) != null) {
 *       est.registrar(registro);
 *   }
 *   List&lt;Map.Entry&lt;String, Long&gt;&gt; top = est.topSustancias(3);
 * </pre>
 *
 * @version 2.0
 */
public class Estadigrafo {

    private final int columnaSustancia;
    private final int columnaAnio;
    private final int[] otrasColumnas;
    private final Set<String> codigosFaltantes;

    /** Estadísticas por columna, en el orden: sustancia, año, otras. */
    private final Map<Integer, EstadisticaColumna> columnas = new LinkedHashMap<>();

    /** año -> (sustancia -> frecuencia) */
    private final Map<String, Map<String, Long>> porAnio = new HashMap<>();

    private long registros;

    /**
     * Crea un estadígrafo que considera faltantes el campo vacío y el -9 de TEDS.
     *
     * @param encabezado       encabezado del CSV, para nombrar las columnas.
     * @param columnaSustancia índice (desde 0) de la columna de sustancia.
     * @param columnaAnio      índice de la columna de año.
     * @param otrasColumnas    índices de columnas adicionales a resumir.
     */
    public Estadigrafo(String[] encabezado, int columnaSustancia, int columnaAnio,
                       int... otrasColumnas) {
        this(encabezado, EstadisticaColumna.FALTANTES_TEDS,
                columnaSustancia, columnaAnio, otrasColumnas);
    }

    /**
     * Igual que el anterior, pero con códigos de dato faltante propios
     * (por ejemplo, para un CSV que no sea de TEDS).
     */
    public Estadigrafo(String[] encabezado, Set<String> codigosFaltantes,
                       int columnaSustancia, int columnaAnio, int... otrasColumnas) {
        this.columnaSustancia = columnaSustancia;
        this.columnaAnio = columnaAnio;
        this.otrasColumnas = otrasColumnas.clone();
        this.codigosFaltantes = Set.copyOf(codigosFaltantes);

        agregarColumna(encabezado, columnaSustancia);
        agregarColumna(encabezado, columnaAnio);
        for (int c : this.otrasColumnas) {
            agregarColumna(encabezado, c);
        }
    }

    private void agregarColumna(String[] encabezado, int indice) {
        if (indice < 0 || indice >= encabezado.length) {
            throw new IllegalArgumentException("La columna " + indice + " no existe en el encabezado.");
        }
        columnas.putIfAbsent(indice,
                new EstadisticaColumna(indice, encabezado[indice], codigosFaltantes));
    }

    /**
     * Busca el índice de una columna por su nombre.
     *
     * @throws IllegalArgumentException si no existe.
     */
    public static int indice(String[] encabezado, String nombre) {
        for (int i = 0; i < encabezado.length; i++) {
            if (encabezado[i].strip().equals(nombre)) {
                return i;
            }
        }
        throw new IllegalArgumentException("No existe la columna " + nombre);
    }

    // ------------------------------------------------------------ acumulación

    /**
     * Procesa un registro completo del CSV.
     *
     * @param registro campos del registro, como los devuelve CSVReader.
     */
    public void registrar(String[] registro) {
        registros++;

        for (EstadisticaColumna columna : columnas.values()) {
            columna.registrar(registro);
        }

        String sustancia = campo(registro, columnaSustancia);
        String anio = campo(registro, columnaAnio);
        if (sustancia != null && anio != null) {
            Map<String, Long> frecuencias = porAnio.get(anio);
            if (frecuencias == null) {
                frecuencias = new HashMap<>();
                porAnio.put(anio, frecuencias);
            }
            sumar(frecuencias, sustancia, 1);
        }
    }

    /** Devuelve el campo limpio, o null si falta o es un código de faltante. */
    private String campo(String[] registro, int indice) {
        if (indice >= registro.length) {
            return null;
        }
        String valor = registro[indice].strip();
        return codigosFaltantes.contains(valor) ? null : valor;
    }

    /**
     * Une los resultados parciales de otro Worker.
     *
     * @throws IllegalArgumentException si el otro analiza columnas distintas.
     */
    public void combinar(Estadigrafo otro) {
        if (otro.columnaSustancia != columnaSustancia
                || otro.columnaAnio != columnaAnio
                || !Arrays.equals(otro.otrasColumnas, otrasColumnas)) {
            throw new IllegalArgumentException(
                    "Solo se pueden combinar estadígrafos de las mismas columnas.");
        }

        registros += otro.registros;

        for (Map.Entry<Integer, EstadisticaColumna> e : otro.columnas.entrySet()) {
            columnas.get(e.getKey()).combinar(e.getValue());
        }

        for (Map.Entry<String, Map<String, Long>> anio : otro.porAnio.entrySet()) {
            Map<String, Long> destino = porAnio.get(anio.getKey());
            if (destino == null) {
                destino = new HashMap<>();
                porAnio.put(anio.getKey(), destino);
            }
            for (Map.Entry<String, Long> e : anio.getValue().entrySet()) {
                sumar(destino, e.getKey(), e.getValue());
            }
        }
    }

    // ------------------------------------------------------------- consultas

    public long getRegistros() {
        return registros;
    }

    /** Estadísticas de la columna de sustancia. */
    public EstadisticaColumna getSustancia() {
        return columnas.get(columnaSustancia);
    }

    /** Estadísticas de la columna de año. */
    public EstadisticaColumna getAnio() {
        return columnas.get(columnaAnio);
    }

    /**
     * Estadísticas de cualquier columna analizada.
     *
     * @throws IllegalArgumentException si la columna no se pidió al crear el objeto.
     */
    public EstadisticaColumna getColumna(int indice) {
        EstadisticaColumna c = columnas.get(indice);
        if (c == null) {
            throw new IllegalArgumentException("La columna " + indice + " no se está analizando.");
        }
        return c;
    }

    /**
     * Las n sustancias más frecuentes, de mayor a menor frecuencia.
     * En caso de empate se ordenan por código.
     */
    public List<Map.Entry<String, Long>> topSustancias(int n) {
        return top(getSustancia().tablaFrecuencias(), n);
    }

    /** Las n sustancias más frecuentes en un año. Vacía si el año no aparece. */
    public List<Map.Entry<String, Long>> topSustancias(String anio, int n) {
        Map<String, Long> frecuencias = porAnio.getOrDefault(anio, Map.of());
        return top(new ArrayList<>(frecuencias.entrySet()), n);
    }

    private static List<Map.Entry<String, Long>> top(List<Map.Entry<String, Long>> tabla, int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n no puede ser negativo.");
        }
        List<Map.Entry<String, Long>> orden = new ArrayList<>(tabla);
        Collections.sort(orden, new ComparadorTop());
        return orden.subList(0, Math.min(n, orden.size()));
    }

    /**
     * Frecuencias de sustancias agrupadas por año: año -> (sustancia -> frecuencia).
     * Los años quedan ordenados. Solo cuenta registros con sustancia y año válidos.
     */
    public Map<String, Map<String, Long>> frecuenciasPorAnio() {
        Map<String, Map<String, Long>> copia = new TreeMap<>(new ComparadorCodigos());
        for (Map.Entry<String, Map<String, Long>> anio : porAnio.entrySet()) {
            Map<String, Long> ordenado = new TreeMap<>(new ComparadorCodigos());
            ordenado.putAll(anio.getValue());
            copia.put(anio.getKey(), Collections.unmodifiableMap(ordenado));
        }
        return Collections.unmodifiableMap(copia);
    }

    /** Total de registros con sustancia válida en un año. */
    public long totalAnio(String anio) {
        long total = 0;
        for (long f : porAnio.getOrDefault(anio, Map.of()).values()) {
            total += f;
        }
        return total;
    }

    // -------------------------------------------------------------- salidas

    /** Reporte de texto: top 3, top 3 por año y el resumen de cada columna. */
    public String reporte() {
        StringBuilder sb = new StringBuilder();
        String nl = System.lineSeparator();
        String linea = "=".repeat(50) + nl;

        sb.append(linea).append("ESTADÍGRAFO").append(nl).append(linea);
        sb.append(String.format("Registros procesados: %,d%n%n", registros));

        EstadisticaColumna sustancia = getSustancia();
        sb.append("Top 3 de ").append(sustancia.getNombre()).append(':').append(nl);
        int lugar = 1;
        for (Map.Entry<String, Long> e : topSustancias(3)) {
            sb.append(String.format("  %d. %-8s %,12d  (%.2f%%)%n",
                    lugar++, e.getKey(), e.getValue(), 100 * sustancia.proporcion(e.getKey())));
        }

        sb.append(nl).append("Top 3 por ").append(getAnio().getNombre()).append(':').append(nl);
        for (String anio : frecuenciasPorAnio().keySet()) {
            long total = totalAnio(anio);
            sb.append(String.format("  %s (%,d):", anio, total));
            for (Map.Entry<String, Long> e : topSustancias(anio, 3)) {
                sb.append(String.format("  %s=%.1f%%", e.getKey(), 100.0 * e.getValue() / total));
            }
            sb.append(nl);
        }
        sb.append(nl);

        for (EstadisticaColumna c : columnas.values()) {
            sb.append(c.reporte());
        }
        return sb.toString();
    }

    /**
     * Guarda las frecuencias por año en formato largo
     * (año, sustancia, frecuencia, proporción dentro del año),
     * listo para graficar en Excel, Python o R.
     */
    public void guardarFrecuenciasPorAnio(Path ruta) throws IOException {
        try (CSVWriter escritor = new CSVWriter(ruta)) {
            escritor.escribirEncabezado(new String[]{
                    getAnio().getNombre(), getSustancia().getNombre(), "frecuencia", "proporcion"});
            for (Map.Entry<String, Map<String, Long>> anio : frecuenciasPorAnio().entrySet()) {
                long total = totalAnio(anio.getKey());
                for (Map.Entry<String, Long> e : anio.getValue().entrySet()) {
                    escritor.escribirRegistro(new String[]{
                            anio.getKey(), e.getKey(),
                            Long.toString(e.getValue()),
                            Double.toString((double) e.getValue() / total)});
                }
            }
        }
    }

    // ------------------------------------------------------------ auxiliares

    /** Suma una cantidad a la frecuencia de una clave (la crea si no existe). */
    private static void sumar(Map<String, Long> frecuencias, String clave, long cantidad) {
        Long actual = frecuencias.get(clave);
        frecuencias.put(clave, actual == null ? cantidad : actual + cantidad);
    }

    /** Ordena por frecuencia de mayor a menor; en empate, por código. */
    private static class ComparadorTop implements Comparator<Map.Entry<String, Long>> {
        @Override
        public int compare(Map.Entry<String, Long> a, Map.Entry<String, Long> b) {
            int porFrecuencia = Long.compare(b.getValue(), a.getValue());
            if (porFrecuencia != 0) {
                return porFrecuencia;
            }
            return a.getKey().compareTo(b.getKey());
        }
    }

    /**
     * Ordena códigos como números cuando ambos lo son ("2" antes que "10")
     * y como texto en otro caso.
     */
    static class ComparadorCodigos implements Comparator<String> {
        @Override
        public int compare(String a, String b) {
            try {
                return Double.compare(Double.parseDouble(a), Double.parseDouble(b));
            } catch (NumberFormatException e) {
                return a.compareTo(b);
            }
        }
    }
}

package comun.estadistica;

import comun.CSVWriter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Acumula los estadígrafos de UNA columna de un archivo CSV
 * conforme se leen los registros, sin guardar los registros en memoria.
 *
 * Calcula:
 * - Conteos: registros válidos, faltantes y no numéricos.
 * - Frecuencias absolutas y relativas de cada valor, y la moda.
 * - Si la columna es numérica: suma, mínimo, máximo, media,
 *   varianza, desviación estándar, coeficiente de variación,
 *   mediana, cuartiles y percentiles.
 *
 * Es la pieza que usa {@link Estadigrafo} para cada columna que analiza.
 *
 * Uso en la versión concurrente (patrón Manager-Worker):
 * cada Worker crea su propia instancia y la llena con su subarchivo;
 * al final el Manager une los resultados con {@link #combinar(EstadisticaColumna)}.
 * Por eso esta clase NO está sincronizada: cada instancia la usa un solo hilo.
 *
 * <pre>
 *   EstadisticaColumna edad = new EstadisticaColumna(19, "AGE", EstadisticaColumna.FALTANTES_TEDS);
 *   while ((registro = lector.leerRegistro()) != null) {
 *       edad.registrar(registro);
 *   }
 *   System.out.println(edad.reporte());
 * </pre>
 *
 * @version 1.0
 */
public class EstadisticaColumna {

    /** Valores que TEDS usa para indicar dato faltante. */
    public static final Set<String> FALTANTES_TEDS = Set.of("", "-9");

    /**
     * Máximo de valores distintos cuyas frecuencias se guardan.
     * Las columnas de TEDS son códigos (pocos valores distintos), pero una
     * columna continua podría tener millones; pasado este límite se dejan
     * de contar frecuencias para no agotar la memoria.
     */
    public static final int MAX_VALORES_DISTINTOS = 10_000;

    private final int columna;
    private final String nombre;
    private final Set<String> codigosFaltantes;

    // Conteos
    private long validos;
    private long faltantes;
    private long noNumericos;
    private long fueraDeRango;

    // Frecuencias por valor (tal como aparece en el CSV)
    private final Map<String, Long> frecuencias = new HashMap<>();
    private boolean frecuenciasDesbordadas;

    // Acumuladores numéricos (algoritmo de Welford)
    private long n;
    private double media;
    private double m2;          // suma de (x - media)^2
    private double suma;
    private double minimo = Double.POSITIVE_INFINITY;
    private double maximo = Double.NEGATIVE_INFINITY;

    /**
     * @param columna          índice de la columna (empieza en 0).
     * @param nombre           nombre de la columna, para los reportes.
     * @param codigosFaltantes valores que se cuentan como dato faltante.
     */
    public EstadisticaColumna(int columna, String nombre, Set<String> codigosFaltantes) {
        if (columna < 0) {
            throw new IllegalArgumentException("El índice de columna no puede ser negativo.");
        }
        this.columna = columna;
        this.nombre = nombre;
        this.codigosFaltantes = Set.copyOf(codigosFaltantes);
    }

    /** Crea un estadígrafo que solo considera faltante el campo vacío. */
    public EstadisticaColumna(int columna, String nombre) {
        this(columna, nombre, Set.of(""));
    }

    // ------------------------------------------------------------ acumulación

    /**
     * Toma el campo de la columna de este estadígrafo y lo acumula.
     * Si el registro tiene menos campos, se cuenta como fuera de rango.
     *
     * @param registro campos de un registro, como los devuelve CSVReader.
     */
    public void registrar(String[] registro) {
        if (columna >= registro.length) {
            fueraDeRango++;
            return;
        }
        agregarValor(registro[columna]);
    }

    /** Acumula un valor de la columna. */
    public void agregarValor(String valorOriginal) {
        String valor = valorOriginal.strip();

        if (codigosFaltantes.contains(valor)) {
            faltantes++;
            return;
        }

        validos++;
        contarFrecuencia(valor);

        try {
            acumularNumero(Double.parseDouble(valor));
        } catch (NumberFormatException e) {
            noNumericos++;      // columna de texto: solo cuenta para frecuencias
        }
    }

    private void contarFrecuencia(String valor) {
        if (frecuenciasDesbordadas) {
            return;
        }
        if (!frecuencias.containsKey(valor) && frecuencias.size() >= MAX_VALORES_DISTINTOS) {
            frecuenciasDesbordadas = true;
            frecuencias.clear();
            return;
        }
        Long actual = frecuencias.get(valor);
        frecuencias.put(valor, actual == null ? 1L : actual + 1);
    }

    /**
     * Actualiza media y varianza en una sola pasada (Welford).
     * Es más estable que acumular suma de x y suma de x^2.
     */
    private void acumularNumero(double x) {
        n++;
        double delta = x - media;
        media += delta / n;
        m2 += delta * (x - media);
        suma += x;
        minimo = Math.min(minimo, x);
        maximo = Math.max(maximo, x);
    }

    /**
     * Une los resultados de otro estadígrafo de la misma columna.
     * Es el paso que hace el Manager con los resultados de cada Worker.
     * La media y la varianza se combinan con la fórmula de Chan et al.
     *
     * @param otro estadígrafo parcial de otro Worker.
     * @throws IllegalArgumentException si es de otra columna.
     */
    public void combinar(EstadisticaColumna otro) {
        if (otro.columna != columna) {
            throw new IllegalArgumentException(
                    "No se pueden combinar las columnas " + columna + " y " + otro.columna);
        }

        validos += otro.validos;
        faltantes += otro.faltantes;
        noNumericos += otro.noNumericos;
        fueraDeRango += otro.fueraDeRango;

        if (frecuenciasDesbordadas || otro.frecuenciasDesbordadas) {
            frecuenciasDesbordadas = true;
            frecuencias.clear();
        } else {
            for (Map.Entry<String, Long> e : otro.frecuencias.entrySet()) {
                Long actual = frecuencias.get(e.getKey());
                frecuencias.put(e.getKey(), actual == null ? e.getValue() : actual + e.getValue());
            }
            if (frecuencias.size() > MAX_VALORES_DISTINTOS) {
                frecuenciasDesbordadas = true;
                frecuencias.clear();
            }
        }

        if (otro.n > 0) {
            long total = n + otro.n;
            double delta = otro.media - media;
            m2 = m2 + otro.m2 + delta * delta * ((double) n * otro.n / total);
            media = media + delta * otro.n / total;
            n = total;
            suma += otro.suma;
            minimo = Math.min(minimo, otro.minimo);
            maximo = Math.max(maximo, otro.maximo);
        }
    }

    // ------------------------------------------------------------- consultas

    public int getColumna()          { return columna; }
    public String getNombre()        { return nombre; }
    public long getValidos()         { return validos; }
    public long getFaltantes()       { return faltantes; }
    public long getNoNumericos()     { return noNumericos; }
    public long getFueraDeRango()    { return fueraDeRango; }
    public long getNumericos()       { return n; }

    /** La columna es numérica si todos sus valores válidos son números. */
    public boolean esNumerica()      { return n > 0 && noNumericos == 0; }

    /** Indica si se dejaron de contar frecuencias por exceso de valores distintos. */
    public boolean frecuenciasDisponibles() { return !frecuenciasDesbordadas; }

    public double getSuma()          { return n == 0 ? Double.NaN : suma; }
    public double getMinimo()        { return n == 0 ? Double.NaN : minimo; }
    public double getMaximo()        { return n == 0 ? Double.NaN : maximo; }
    public double getMedia()         { return n == 0 ? Double.NaN : media; }

    /** Varianza muestral (divide entre n - 1). */
    public double getVarianza()      { return n < 2 ? Double.NaN : m2 / (n - 1); }

    /** Varianza poblacional (divide entre n). */
    public double getVarianzaPoblacional() { return n == 0 ? Double.NaN : m2 / n; }

    public double getDesviacion()    { return Math.sqrt(getVarianza()); }

    /** Coeficiente de variación en porcentaje. */
    public double getCoeficienteVariacion() {
        return media == 0 ? Double.NaN : getDesviacion() / Math.abs(media) * 100;
    }

    /** Frecuencia absoluta de un valor (0 si no aparece). */
    public long frecuencia(String valor) {
        return frecuencias.getOrDefault(valor, 0L);
    }

    /** Frecuencia relativa de un valor respecto a los registros válidos. */
    public double proporcion(String valor) {
        return validos == 0 ? Double.NaN : (double) frecuencia(valor) / validos;
    }

    /**
     * Tabla de frecuencias ordenada: numéricamente si la columna es
     * numérica, alfabéticamente si es de texto.
     */
    public List<Map.Entry<String, Long>> tablaFrecuencias() {
        List<Map.Entry<String, Long>> tabla = new ArrayList<>(frecuencias.entrySet());
        if (esNumerica()) {
            Collections.sort(tabla, new ComparadorNumerico());
        } else {
            Collections.sort(tabla, new ComparadorTexto());
        }
        return tabla;
    }

    /** Valores con la frecuencia máxima. Vacía si no hay frecuencias. */
    public List<String> modas() {
        long max = 0;
        for (long f : frecuencias.values()) {
            max = Math.max(max, f);
        }
        List<String> modas = new ArrayList<>();
        for (Map.Entry<String, Long> e : tablaFrecuencias()) {
            if (e.getValue() == max) {
                modas.add(e.getKey());
            }
        }
        return modas;
    }

    /**
     * Percentil p (0 a 100) con interpolación lineal, igual que
     * PERCENTIL.INC de Excel. Se obtiene de las frecuencias acumuladas,
     * así que solo existe para columnas numéricas con frecuencias disponibles.
     *
     * @return el percentil, o NaN si no se puede calcular.
     */
    public double percentil(double p) {
        if (p < 0 || p > 100) {
            throw new IllegalArgumentException("El percentil debe estar entre 0 y 100.");
        }
        if (!esNumerica() || frecuenciasDesbordadas) {
            return Double.NaN;
        }
        double h = (n - 1) * (p / 100.0);
        long abajo = (long) Math.floor(h);
        double xAbajo = valorEnPosicion(abajo);
        double xArriba = valorEnPosicion(Math.min(abajo + 1, n - 1));
        return xAbajo + (h - abajo) * (xArriba - xAbajo);
    }

    public double mediana()       { return percentil(50); }
    public double primerCuartil() { return percentil(25); }
    public double tercerCuartil() { return percentil(75); }

    /** Valor que ocuparía la posición k (desde 0) si los datos estuvieran ordenados. */
    private double valorEnPosicion(long k) {
        long acumulada = 0;
        for (Map.Entry<String, Long> e : tablaFrecuencias()) {
            acumulada += e.getValue();
            if (k < acumulada) {
                return Double.parseDouble(e.getKey());
            }
        }
        throw new IllegalStateException("Posición fuera de los datos: " + k);
    }

    // -------------------------------------------------------------- salidas

    /** Reporte de texto para la consola. */
    public String reporte() {
        StringBuilder sb = new StringBuilder();
        String linea = "-".repeat(50) + System.lineSeparator();

        sb.append(linea);
        sb.append(String.format("Columna %d: %s%n", columna + 1, nombre));
        sb.append(linea);
        sb.append(String.format("%-28s %,d%n", "Registros válidos", validos));
        sb.append(String.format("%-28s %,d%n", "Faltantes", faltantes));
        if (fueraDeRango > 0) {
            sb.append(String.format("%-28s %,d%n", "Registros sin esa columna", fueraDeRango));
        }

        if (esNumerica()) {
            sb.append(linea);
            fila(sb, "Media", getMedia());
            fila(sb, "Desviación estándar", getDesviacion());
            fila(sb, "Coef. de variación (%)", getCoeficienteVariacion());
            fila(sb, "Mínimo", getMinimo());
            fila(sb, "Q1", primerCuartil());
            fila(sb, "Mediana", mediana());
            fila(sb, "Q3", tercerCuartil());
            fila(sb, "Máximo", getMaximo());
        } else if (n > 0) {
            sb.append(String.format("(%,d valores no numéricos: solo se reportan frecuencias)%n",
                    noNumericos));
        }

        sb.append(linea);
        if (frecuenciasDesbordadas) {
            sb.append(String.format("Más de %,d valores distintos: no se calcularon frecuencias.%n",
                    MAX_VALORES_DISTINTOS));
        } else {
            sb.append(String.format("%-14s %14s %10s%n", "Valor", "Frecuencia", "%"));
            for (Map.Entry<String, Long> e : tablaFrecuencias()) {
                sb.append(String.format("%-14s %,14d %9.2f%%%n",
                        e.getKey(), e.getValue(), 100.0 * e.getValue() / validos));
            }
            sb.append("Moda: ").append(String.join(", ", modas())).append(System.lineSeparator());
        }
        sb.append(linea);
        return sb.toString();
    }

    private static void fila(StringBuilder sb, String etiqueta, double valor) {
        String texto = Double.isNaN(valor) ? "no disponible" : String.format("%,.4f", valor);
        sb.append(String.format("%-28s %s%n", etiqueta, texto));
    }

    /**
     * Guarda la tabla de frecuencias como CSV (valor, frecuencia, proporción)
     * para graficarla en otro programa durante el análisis de datos.
     */
    public void guardarFrecuencias(Path ruta) throws IOException {
        if (frecuenciasDesbordadas) {
            throw new IllegalStateException("La columna tiene demasiados valores distintos.");
        }
        try (CSVWriter escritor = new CSVWriter(ruta)) {
            escritor.escribirEncabezado(new String[]{nombre, "frecuencia", "proporcion"});
            for (Map.Entry<String, Long> e : tablaFrecuencias()) {
                escritor.escribirRegistro(new String[]{
                        e.getKey(),
                        Long.toString(e.getValue()),
                        Double.toString((double) e.getValue() / validos)
                });
            }
        }
    }

    // ------------------------------------------------------------ auxiliares

    /** Ordena la tabla por el valor numérico de la clave. */
    private static class ComparadorNumerico implements Comparator<Map.Entry<String, Long>> {
        @Override
        public int compare(Map.Entry<String, Long> a, Map.Entry<String, Long> b) {
            return Double.compare(Double.parseDouble(a.getKey()), Double.parseDouble(b.getKey()));
        }
    }

    /** Ordena la tabla alfabéticamente por la clave. */
    private static class ComparadorTexto implements Comparator<Map.Entry<String, Long>> {
        @Override
        public int compare(Map.Entry<String, Long> a, Map.Entry<String, Long> b) {
            return a.getKey().compareTo(b.getKey());
        }
    }
}

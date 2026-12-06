package comun;

import comun.estadistica.Estadigrafo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Resultado de procesar un archivo completo (versión secuencial) o un
 * fragmento (un Worker): los contadores, con el record
 * {@link ResultadoProcesamiento}, y el estadígrafo de los registros
 * que cumplieron el criterio.
 *
 * Cada Worker devuelve el suyo; el Manager los une con
 * {@link #combinar(ResultadoParcial)}. Por eso no está sincronizado.
 *
 * @version 1.0
 */
public class ResultadoParcial {

    private ResultadoProcesamiento contadores;
    private final Estadigrafo estadigrafo;   // null si el CSV no es de TEDS

    public ResultadoParcial(ResultadoProcesamiento contadores, Estadigrafo estadigrafo) {
        this.contadores = contadores;
        this.estadigrafo = estadigrafo;
    }

    /** Resultado vacío, para empezar a combinar. */
    public static ResultadoParcial vacio(Estadigrafo estadigrafo) {
        return new ResultadoParcial(new ResultadoProcesamiento(0, 0, 0, 0), estadigrafo);
    }

    /** Suma los contadores y combina las estadísticas de otro resultado parcial. */
    public void combinar(ResultadoParcial otro) {
        contadores = contadores.combinar(otro.contadores);
        if (estadigrafo != null && otro.estadigrafo != null) {
            estadigrafo.combinar(otro.estadigrafo);
        }
    }

    public ResultadoProcesamiento getContadores() { return contadores; }
    public Estadigrafo getEstadigrafo()           { return estadigrafo; }

    /** Resumen de conteos y rendimiento para la consola. */
    public String resumen(double segundos) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Registros leídos:        %,15d%n", contadores.procesados()));
        sb.append(String.format("Cumplen el criterio:     %,15d%n", contadores.aceptados()));
        sb.append(String.format("No cumplen el criterio:  %,15d%n", contadores.descartados()));
        sb.append(String.format("Enviados al log:         %,15d%n", contadores.invalidos()));
        sb.append(String.format("Tiempo total:            %15.3f s%n", segundos));
        if (segundos > 0) {
            sb.append(String.format("Rendimiento:             %,15.0f líneas/s%n",
                    MedidorRendimiento.lineasPorSegundo(contadores.procesados(), segundos)));
        }
        return sb.toString();
    }

    /**
     * Guarda el reporte del estadígrafo (texto) y las frecuencias por año (CSV)
     * con el prefijo indicado. No hace nada si no hay estadígrafo.
     *
     * @return true si se guardaron las estadísticas.
     */
    public boolean guardarEstadisticas(Path carpeta, String prefijo) throws IOException {
        if (estadigrafo == null) {
            return false;
        }
        Files.writeString(carpeta.resolve(prefijo + "_estadisticas.txt"),
                estadigrafo.reporte(), StandardCharsets.UTF_8);
        estadigrafo.guardarFrecuenciasPorAnio(carpeta.resolve(prefijo + "_frecuencias_por_anio.csv"));
        return true;
    }
}

package concurrente;

import comun.ProcesadorArchivo;
import comun.ResultadoParcial;

import java.util.concurrent.Callable;

/**
 * Worker del patrón Manager-Worker: procesa UN fragmento del archivo.
 *
 * Implementa Callable (y no Runnable) porque devuelve un resultado, sus
 * conteos y su estadígrafo parcial, y porque puede lanzar excepciones.
 * El Manager recibe ambas cosas a través del Future que devuelve submit().
 *
 * Cada Worker abre su propio lector y llena su propio resultado; lo único
 * que comparte con los demás son el archivo de salida y el log, que están
 * sincronizados.
 *
 * @version 1.0
 */
public class Worker implements Callable<ResultadoParcial> {

    private final FragmentoCSV fragmento;
    private final ProcesadorArchivo procesador;

    public Worker(FragmentoCSV fragmento, ProcesadorArchivo procesador) {
        this.fragmento = fragmento;
        this.procesador = procesador;
    }

    @Override
    public ResultadoParcial call() throws Exception {
        return procesador.procesar(fragmento.getRuta(), fragmento.getPrimeraLinea());
    }

    public FragmentoCSV getFragmento() {
        return fragmento;
    }
}

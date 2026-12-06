package concurrente;

import comun.CSVWriter;
import comun.Consulta;
import comun.ErrorLogger;
import comun.MedidorRendimiento;
import comun.ProcesadorArchivo;
import comun.ResultadoParcial;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Manager del patrón Manager-Worker.
 *
 * 1. Divide el archivo en subarchivos dentro de una carpeta temporal.
 * 2. Abre UN archivo de salida y UN log, compartidos por todos los Workers.
 * 3. Crea un pool de hilos y envía un Worker por subarchivo.
 * 4. Espera cada resultado con Future.get() y los combina.
 * 5. Pase lo que pase, cierra el pool y borra la carpeta temporal.
 *
 * @version 1.0
 */
public class Manager {

    private final Consulta consulta;
    private final int numeroSubarchivos;
    private final boolean hilosVirtuales;

    /**
     * @param consulta          lo que pidió el usuario.
     * @param numeroSubarchivos en cuántas partes se divide el archivo.
     * @param hilosVirtuales    true para un hilo virtual por tarea;
     *                          false para un pool fijo con un hilo por subarchivo.
     */
    public Manager(Consulta consulta, int numeroSubarchivos, boolean hilosVirtuales) {
        if (numeroSubarchivos <= 0) {
            throw new IllegalArgumentException("El número de subarchivos debe ser positivo.");
        }
        this.consulta = consulta;
        this.numeroSubarchivos = numeroSubarchivos;
        this.hilosVirtuales = hilosVirtuales;
    }

    /**
     * Ejecuta todo el procesamiento concurrente.
     *
     * @param salida archivo de salida único.
     * @param log    archivo de errores.
     * @throws IOException          si falla la división o la apertura de archivos.
     * @throws InterruptedException si interrumpen al hilo principal mientras espera.
     */
    public Ejecucion ejecutar(Path salida, Path log) throws IOException, InterruptedException {
        long inicio = MedidorRendimiento.iniciar();
        DivisorCSV divisor = new DivisorCSV();
        Path carpetaTemporal = divisor.crearCarpetaTemporal();

        ResultadoParcial total = ResultadoParcial.vacio(consulta.crearEstadigrafo());
        int fallidos = 0;
        int hilos;
        int numeroFragmentos;
        double segundosDivision;

        try {
            try (CSVWriter escritor = new CSVWriter(salida);
                 ErrorLogger errores = new ErrorLogger(log)) {

                escritor.escribirEncabezado(consulta.getEncabezadoSalida());

                // 1. División
                long inicioDivision = MedidorRendimiento.iniciar();
                List<FragmentoCSV> fragmentos =
                        divisor.dividir(consulta.getArchivo(), numeroSubarchivos, carpetaTemporal);
                segundosDivision = MedidorRendimiento.segundosTranscurridos(inicioDivision);
                numeroFragmentos = fragmentos.size();

                // 2. Pool de hilos: un hilo por subarchivo (o un hilo virtual por tarea)
                hilos = hilosVirtuales ? 0 : Math.max(1, numeroFragmentos);
                ExecutorService pool = hilosVirtuales
                        ? Executors.newVirtualThreadPerTaskExecutor()
                        : Executors.newFixedThreadPool(hilos);

                try {
                    // 3. Reparto: todos los Workers comparten el mismo procesador,
                    //    que a su vez comparte el escritor y el log sincronizados.
                    ProcesadorArchivo procesador = new ProcesadorArchivo(consulta, escritor, errores);
                    List<Future<ResultadoParcial>> futuros = new ArrayList<>();
                    for (FragmentoCSV fragmento : fragmentos) {
                        futuros.add(pool.submit(new Worker(fragmento, procesador)));
                    }

                    // 4. Recolección: get() espera, sin consumir CPU, a que cada Worker termine.
                    for (int i = 0; i < futuros.size(); i++) {
                        try {
                            total.combinar(futuros.get(i).get());
                        } catch (ExecutionException e) {
                            fallidos++;
                            FragmentoCSV f = fragmentos.get(i);
                            errores.registrar(f.getPrimeraLinea(), f.getRuta().getFileName().toString(),
                                    "No se pudo procesar el fragmento completo ("
                                            + f.getCantidadRegistros() + " registros): " + e.getCause());
                        }
                    }
                } finally {
                    pool.shutdown();
                }
            }   // aquí se cierran (y vacían al disco) la salida y el log
        } finally {
            // 5. La carpeta temporal se borra aunque haya habido errores.
            divisor.eliminarTemporales(carpetaTemporal);
        }

        double segundosTotales = MedidorRendimiento.segundosTranscurridos(inicio);
        return new Ejecucion(total, numeroFragmentos, hilos,
                segundosDivision, segundosTotales, fallidos);
    }
}

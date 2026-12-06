package concurrente;

import comun.*;
import comun.estadistica.Estadigrafo;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Manager {

    private Estadigrafo estadigrafo;

    public ResultadoProcesamiento ejecutar(
            Path entrada, Path salida, Path log,
            CSVFilter filtro, ColumnSelector selector,
            int numeroHilos)
            throws IOException, InterruptedException {

        estadigrafo = null;

        if (numeroHilos <= 0) {
            throw new IllegalArgumentException(
                    "Numero de hilos invalido.");
        }

	Path frecuencias = salida.resolveSibling(
        salida.getFileName().toString() + ".frecuencias.csv");

	if (mismaRuta(entrada, salida)
        	|| mismaRuta(entrada, log)
        	|| mismaRuta(salida, log)
        	|| mismaRuta(entrada, frecuencias)
        	|| mismaRuta(salida, frecuencias)
        	|| mismaRuta(log, frecuencias)) {

	    throw new IOException(
        	    "Las rutas deben ser diferentes.");
	}


        // 1. Obtener el encabezado original.

        String[] encabezado;

        try (CSVReader lector = new CSVReader(entrada)) {

            encabezado = lector.getEncabezado();
        }

        CSVValidator validador =
                new CSVValidator(encabezado.length);

        String[] encabezadoSalida =
                selector.seleccionar(encabezado);

        Estadigrafo acumulado =
                crearEstadigrafo(encabezado);

        ResultadoProcesamiento total =
                new ResultadoProcesamiento(0, 0, 0, 0);

        // 2. Preparar la division del archivo.

        DivisorCSV divisor = new DivisorCSV();

        Path carpeta = divisor.crearCarpetaTemporal();

        try {

            List<FragmentoCSV> partes =
                    divisor.dividir(
                            entrada, numeroHilos, carpeta);

            // 3. Abrir los escritores compartidos.

            try (CSVWriter escritor = new CSVWriter(salida);
                 ErrorLogger logger = new ErrorLogger(log)) {

                escritor.escribirEncabezado(encabezadoSalida);

                CSVProcessor procesador = new CSVProcessor(
                        validador, filtro, selector,
                        escritor, logger);

                List<Worker> workers =
                        new ArrayList<Worker>();

                // 4. Crear el pool y ejecutar los Workers.

                if (!partes.isEmpty()) {

                    try (ExecutorService pool =
                            Executors.newFixedThreadPool(
                                    partes.size())) {

                        for (FragmentoCSV parte : partes) {

                            Worker worker = new Worker(
                                    parte,
                                    procesador,
                                    crearEstadigrafo(encabezado));

                            workers.add(worker);

                            pool.execute(worker);
                        }

                        pool.shutdown();
                    }
                }

                // 5. Comprobar si hubo una interrupcion.

                if (Thread.currentThread().isInterrupted()) {

                    throw new InterruptedException(
                            "Procesamiento interrumpido.");
                }

                // 6. Consolidar los resultados.

                for (Worker worker : workers) {

                    total = total.combinar(
                            worker.getResultado());

                    if (acumulado != null) {

                        acumulado.combinar(
                                worker.getEstadigrafo());
                    }
                }
            }

        } finally {

            // 7. Eliminar los archivos temporales.

            divisor.eliminarTemporales(carpeta);
        }

        estadigrafo = acumulado;

        return total;
    }

    private Estadigrafo crearEstadigrafo(String[] encabezado) {

        try {

            int sustancia = Estadigrafo.indice(
                    encabezado, "SUB1");

            int anio = Estadigrafo.indice(
                    encabezado, "ADMYR");

            return new Estadigrafo(
                    encabezado, sustancia, anio);

        } catch (IllegalArgumentException e) {

            return null;
        }
    }

    private boolean mismaRuta(Path a, Path b)
            throws IOException {

        return a.toAbsolutePath().normalize().equals(
                b.toAbsolutePath().normalize())
                || (Files.exists(a) && Files.exists(b)
                && Files.isSameFile(a, b));
    }

    public Estadigrafo getEstadigrafo() {

        return estadigrafo;
    }
}
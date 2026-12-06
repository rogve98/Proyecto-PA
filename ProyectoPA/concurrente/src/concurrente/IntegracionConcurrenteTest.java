package concurrente;

import comun.CSVReader;
import comun.estadistica.Estadigrafo;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class IntegracionConcurrenteTest {

    static Estadigrafo procesar(Path ruta)
            throws IOException {

        try (CSVReader lector = new CSVReader(ruta)) {

            String[] encabezado = lector.getEncabezado();

            int sustancia = Estadigrafo.indice(
                    encabezado, "SUB1");

            int anio = Estadigrafo.indice(
                    encabezado, "ADMYR");

            Estadigrafo estadigrafo = new Estadigrafo(
                    encabezado, sustancia, anio);

            String[] registro;

            while ((registro = lector.leerRegistro()) != null) {

                estadigrafo.registrar(registro);
            }

            return estadigrafo;
        }
    }

    public static void main(String[] args)
            throws IOException {

        Path ruta = Path.of("../data/teds_test.csv");

        DivisorCSV divisor = new DivisorCSV();

	int numeroHilos = divisor.obtenerNumeroProcesadores();

	System.out.println("Procesadores disponibles: " + numeroHilos);

        Estadigrafo secuencial = procesar(ruta);

        Path carpeta = divisor.crearCarpetaTemporal();

        try {

            List<FragmentoCSV> partes =
                    divisor.dividir(ruta, numeroHilos, carpeta);

            List<TareaIntegracion> tareas =
                    new ArrayList<TareaIntegracion>();

            ExecutorService pool =
                    Executors.newFixedThreadPool(numeroHilos);

            try {

                for (FragmentoCSV parte : partes) {

                    TareaIntegracion tarea =
                            new TareaIntegracion(parte.getRuta());

                    tareas.add(tarea);

                    pool.execute(tarea);
                }

            } finally {

                pool.shutdown();

                while (!pool.isTerminated()) {
                    // Esperar a que terminen las tareas.
                }
            }

            Estadigrafo concurrente =
                    tareas.get(0).getResultado();

            for (int i = 1; i < tareas.size(); i++) {

                concurrente.combinar(
                        tareas.get(i).getResultado());
            }

            System.out.println("Registros secuenciales: "
                    + secuencial.getRegistros());

            System.out.println("Registros concurrentes: "
                    + concurrente.getRegistros());

            System.out.println("Cantidad correcta: "
                    + (secuencial.getRegistros()
                    == concurrente.getRegistros()
                    && concurrente.getRegistros() == 100));

            System.out.println("Frecuencias por anio correctas: "
                    + secuencial.frecuenciasPorAnio().equals(
                            concurrente.frecuenciasPorAnio()));

            System.out.println("Top 3 correcto: "
                    + secuencial.topSustancias(3).equals(
                            concurrente.topSustancias(3)));

        } finally {

            divisor.eliminarTemporales(carpeta);
        }

        System.out.println("Carpeta eliminada: "
                + !Files.exists(carpeta));
    }
}

class TareaIntegracion implements Runnable {

    private final Path ruta;
    private Estadigrafo resultado;
    private IOException error;

    public TareaIntegracion(Path ruta) {

        this.ruta = ruta;
    }

    @Override
    public synchronized void run() {

        try {

            resultado = IntegracionConcurrenteTest.procesar(ruta);

        } catch (IOException e) {

            error = e;
        }
    }

    public synchronized Estadigrafo getResultado()
            throws IOException {

        if (error != null) {

            throw error;
        }

        if (resultado == null) {

            throw new IOException("La tarea no produjo resultado.");
        }

        return resultado;
    }
}
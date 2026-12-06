package concurrente;

import comun.*;
import comun.estadistica.Estadigrafo;
import java.io.IOException;
import java.nio.file.Path;


public class Main {

	public static void main(String[] args) {

		if (args.length != 5 && args.length != 6) {

			System.err.println("Uso: java -cp out concurrente.Main " + "entrada salida log columnas criterio [hilos]");

			System.exit(1);

			return;
		}
	
		try {

			//1 Obtener las rutas

			Path entrada = Path.of(args[0]);
			Path salida = Path.of(args[1]);
			Path log = Path.of(args[2]);
	
			//2 Obtener la cantidad de columnas

			int numeroColumnas;

			try (CSVReader lector = new CSVReader(entrada)) {

				numeroColumnas = lector.getNumeroColumnas();
			}

			//3 Configurar el selector y el filtro

			ColumnSelector selector = ColumnSelectorParser.parsear(args[3], numeroColumnas);

			CSVFilter filtro = null;

			if (!args[4].isBlank()) {

				filtro = CSVFilterParser.parsear(args[4], numeroColumnas);

			}

			//4 Determinar la cantidad de hilos

			DivisorCSV divisor = new DivisorCSV();

			int hilos = divisor.obtenerNumeroProcesadores();

			if (args.length == 6) {

				hilos = Integer.parseInt(args[5]);
			}		

		//5 Ejecutar el procesamiento concurrente

		Manager manager = new Manager();

		long inicio = MedidorRendimiento.iniciar();

		ResultadoProcesamiento resultado = manager.ejecutar(entrada, salida, log, filtro, selector, hilos);

		double tiempo = MedidorRendimiento.segundosTranscurridos(inicio);

		//6 Mostrar los resultados

		System.out.println("Hilos solicitados: " + hilos);

                System.out.println(resultado);
	
                System.out.println("Tiempo total (s): " + tiempo);

                System.out.println("Lineas por segundo: "
                        + MedidorRendimiento.lineasPorSegundo(
                                resultado.procesados(), tiempo));

            // 7. Mostrar las estadisticas.

            Estadigrafo estadigrafo =
                    manager.getEstadigrafo();

            if (estadigrafo != null) {

                System.out.println(estadigrafo.reporte());

		Path frecuencias = salida.resolveSibling(salida.getFileName().toString() + ".frecuencias.csv");

		estadigrafo.guardarFrecuenciasPorAnio(frecuencias);
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.err.println("Procesamiento interrumpido.");

            System.exit(1);

        } catch (IOException | IllegalArgumentException e) {

            System.err.println("Error: " + e.getMessage());

            System.exit(1);
        }
    }
}
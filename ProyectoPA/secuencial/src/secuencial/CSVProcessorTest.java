package secuencial;

import comun.*;
import comun.estadistica.Estadigrafo;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;

/**
 * Clase de pruebas de integración para CSVProcessor.
 *
 * Comprueba el funcionamiento conjunto de los componentes
 * de lectura, validación, filtrado, selección de columnas,
 * escritura, registro de errores y análisis estadístico.
 *
 * Utiliza un archivo de prueba que contiene registros
 * aceptados, descartados y registros con errores
 * estructurales y numéricos.
 *
 * Verifica la consistencia de los contadores, el contenido
 * del archivo CSV resultante, la numeración de los errores
 * y las estadísticas acumuladas.
 *
 * Las pruebas se ejecutan sin bibliotecas externas.
 *
 * @version 1.0
 */
public class CSVProcessorTest {

    public static void main(String[] args) {

        Path entrada =
                Path.of("../data/test_procesamiento.csv");

        Path salida =
                Path.of("../data/test_resultado.csv");

        Path errores =
                Path.of("../data/test_errores.log");

        try {

            String[] encabezado;

            try (CSVReader lector = new CSVReader(entrada)) {

                encabezado = lector.getEncabezado();
            }

            CSVValidator validador =
                    new CSVValidator(encabezado.length);

            CSVFilter filtro =
                    CSVFilterParser.parsear(
                            "col4 >= 18",
                            encabezado.length);

            ColumnSelector selector =
                    ColumnSelectorParser.parsear(
                            "1,3",
                            encabezado.length);

            Estadigrafo estadigrafo =
                    new Estadigrafo(encabezado, 2, 1);

            ResultadoProcesamiento resultado;

            try (CSVWriter escritor = new CSVWriter(salida);
                 ErrorLogger logger = new ErrorLogger(errores)) {

                escritor.escribirEncabezado(
                        selector.seleccionar(encabezado));

                CSVProcessor procesador = new CSVProcessor(
                        validador,
                        filtro,
                        selector,
                        escritor,
                        logger
                );

                resultado = procesador.procesar(
                        entrada,
                        2,
                        estadigrafo
                );
            }

            ResultadoProcesamiento esperado =
                    new ResultadoProcesamiento(6, 3, 1, 2);

            System.out.println("Resultado: " + resultado);

            System.out.println("Contadores: "
                    + (resultado.equals(esperado)
                    ? "OK" : "FALLO"));

            List<String> salidaEsperada = List.of(
                    "ID,SUSTANCIA",
                    "1,2",
                    "3,2",
                    "6,2"
            );

            System.out.println("Archivo de salida: "
                    + (Files.readAllLines(salida)
                    .equals(salidaEsperada)
                    ? "OK" : "FALLO"));

            String log = Files.readString(errores);

            boolean logCorrecto =
                    log.contains("Linea: 5")
                            && log.contains("Linea: 6")
                            && log.contains("4,2009,5")
                            && log.contains("5,2010,3,abc");

            System.out.println("Log de errores: "
                    + (logCorrecto ? "OK" : "FALLO"));

            boolean estadisticaCorrecta =
                    estadigrafo.getRegistros() == 3
                            && estadigrafo.getSustancia()
                            .frecuencia("2") == 3;

            System.out.println("Estadígrafo: "
                    + (estadisticaCorrecta
                    ? "OK" : "FALLO"));

        } catch (IOException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}
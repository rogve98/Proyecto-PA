package secuencial;

import comun.CSVWriter;
import comun.ErrorLogger;
import java.io.IOException;
import java.nio.file.Path;

public class ExcepcionesEscrituraTest {

	public static void main(String[] args) {

		Path rutaIncorrecta = 
			Path.of("../carpeta_inexistente/prueba.txt");
		// Prueba 1: ruta incorrecta para CSVWriter

		try (CSVWriter salida = new CSVWriter(rutaIncorrecta)) {
		
		System.out.println("Prueba 1: false");

		} catch (IOException e) {

            System.out.println("Prueba 1: true");
            System.out.println(e.getMessage());
        }

        // Prueba 2: ruta incorrecta para ErrorLogger

        try (ErrorLogger logger = new ErrorLogger(rutaIncorrecta)) {

            System.out.println("Prueba 2: false");

        } catch (IOException e) {

            System.out.println("Prueba 2: true");
            System.out.println(e.getMessage());
        }

        // Prueba 3: escribir en un CSV cerrado

        try (CSVWriter salida = new CSVWriter(
                Path.of("../data/test_cerrado.csv"))) {

            salida.close();

            try {

                salida.escribirRegistro(new String[]{"1", "2006"});

                System.out.println("Prueba 3: false");

            } catch (IOException e) {

                System.out.println("Prueba 3: true");
                System.out.println(e.getMessage());
            }

        } catch (IOException e) {

            System.out.println("Error al preparar prueba 3: "
                    + e.getMessage());
        }

        // Prueba 4: escribir en un log cerrado

        try (ErrorLogger logger = new ErrorLogger(
                Path.of("../data/test_cerrado.log"))) {

            logger.close();

            try {

                logger.registrar(1, "Registro", "Error simulado");

                System.out.println("Prueba 4: false");

            } catch (IOException e) {

                System.out.println("Prueba 4: true");
                System.out.println(e.getMessage());
            }

        } catch (IOException e) {

            System.out.println("Error al preparar prueba 4: "
                    + e.getMessage());
        }
    }
}

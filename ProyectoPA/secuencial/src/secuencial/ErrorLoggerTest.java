package secuencial;

import comun.ErrorLogger;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;

public class ErrorLoggerTest {

    public static void main(String[] args) {

        Path ruta = Path.of("../data/test_errores.log");

        try (ErrorLogger logger = new ErrorLogger(ruta)) {

            logger.registrar(3, "2,2007",
                    "Numero incorrecto de columnas");

            logger.registrar(5, "4,ABC,2",
                    "Anio no valido");

        } catch (IOException e) {

            System.out.println(e.getMessage());
            return;
        }

        try {

            String contenido = Files.readString(ruta);

            System.out.println(contenido);

            System.out.println("Error 1 registrado: "
                    + contenido.contains("Registro: 2,2007"));

            System.out.println("Error 2 registrado: "
                    + contenido.contains("Registro: 4,ABC,2"));

        } catch (IOException e) {

            System.out.println(e.getMessage());
        }
    }
}
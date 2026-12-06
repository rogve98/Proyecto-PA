package secuencial;

import comun.CSVWriter;
import comun.CSVReader;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

public class CSVWriterTest {

    public static void main(String[] args) throws IOException {

        Path ruta = Files.createTempFile("prueba-csv", ".csv");

        String[] encabezado = {"ID", "CIUDAD", "EDAD"};

        String[][] registros = {
            {"1", "Mexico", "25"},
            {"1", "Mexico, CDMX", "25"},
            {"1", "A\"B", "25"},
            {"1", "", "25"},
            {"1", "Mexico", ""},
            {"", "", ""}
        };

        String[] esperados = {
            "1,Mexico,25",
            "1,\"Mexico, CDMX\",25",
            "1,\"A\"\"B\",25",
            "1,,25",
            "1,Mexico,",
            ",,"
        };

        try {

            try (CSVWriter escritor = new CSVWriter(ruta)) {

                escritor.escribirEncabezado(encabezado);

                for (String[] registro : registros) {

                    escritor.escribirRegistro(registro);
                }
            }

            List<String> lineas = Files.readAllLines(ruta);

            boolean escrituraCorrecta =
                    lineas.size() == registros.length + 1
                    && lineas.get(0).equals("ID,CIUDAD,EDAD");

            for (int i = 0; i < esperados.length; i++) {

                boolean correcto = i + 1 < lineas.size()
                        && esperados[i].equals(lineas.get(i + 1));

                System.out.println("Escritura " + (i + 1)
                        + ": " + correcto);

                escrituraCorrecta = escrituraCorrecta && correcto;
            }

            boolean lecturaCorrecta;

            try (CSVReader lector = new CSVReader(ruta)) {

                lecturaCorrecta = Arrays.equals(
                        encabezado, lector.getEncabezado());

                for (int i = 0; i < registros.length; i++) {

                    boolean correcto = Arrays.equals(
                            registros[i], lector.leerRegistro());

                    System.out.println("Lectura " + (i + 1)
                            + ": " + correcto);

                    lecturaCorrecta = lecturaCorrecta && correcto;
                }

                lecturaCorrecta = lecturaCorrecta
                        && lector.leerRegistro() == null;
            }

            System.out.println("Escritura correcta: "
                    + escrituraCorrecta);

            System.out.println("Lectura correcta: "
                    + lecturaCorrecta);

            if (!escrituraCorrecta || !lecturaCorrecta) {

                throw new IllegalStateException(
                        "La prueba de CSVWriter fallo.");
            }

        } finally {

            Files.deleteIfExists(ruta);
        }
    }
}